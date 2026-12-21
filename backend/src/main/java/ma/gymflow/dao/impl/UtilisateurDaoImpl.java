package ma.gymflow.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ma.gymflow.dao.IUtilisateurDao;
import ma.gymflow.model.Membre;
import ma.gymflow.model.Utilisateur;
import ma.gymflow.utils.PasswordUtil;
import ma.gymflow.utils.SingletonConnection;

/** Requêtes JDBC des comptes administrateur et adhérent. */
public class UtilisateurDaoImpl implements IUtilisateurDao {
    private final SingletonConnection database = SingletonConnection.getInstance();

    @Override
    public List<Utilisateur> findAll() throws SQLException {
        String sql = "SELECT id, nom, email, user_role, membre_id FROM users ORDER BY nom";
        List<Utilisateur> users = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                users.add(map(result, false));
            }
        }
        return users;
    }

    @Override
    public Optional<Utilisateur> findByEmail(String email) throws SQLException {
        String sql = "SELECT id, nom, email, password_hash, user_role, membre_id "
                + "FROM users WHERE email = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result, true)) : Optional.empty();
            }
        }
    }

    @Override
    public void create(Utilisateur user) throws SQLException {
        String sql = "INSERT INTO users(nom, email, password_hash, user_role) "
                + "VALUES (?, ?, ?, 'ADMIN')";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getNom());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.executeUpdate();
        }
    }

    @Override
    public void createClientAccount(Utilisateur user, Membre member) throws SQLException {
        String memberSql = "INSERT INTO membres(nom, prenom, email, telephone, sexe, forfait, "
                + "abonnement_id, statut) VALUES (?, ?, ?, ?, ?, 'Starter', ?, 'Actif')";
        String userSql = "INSERT INTO users(nom, email, password_hash, user_role, membre_id) "
                + "VALUES (?, ?, ?, 'CLIENT', ?)";

        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int memberId;
                try (PreparedStatement statement = connection.prepareStatement(
                        memberSql, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, member.getNom());
                    statement.setString(2, member.getPrenom());
                    statement.setString(3, member.getEmail());
                    statement.setString(4, member.getTelephone());
                    statement.setString(5, member.getSexe());
                    statement.setInt(6, getSubscriptionId(connection, member.getForfait()));
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Identifiant du membre introuvable.");
                        }
                        memberId = keys.getInt(1);
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(userSql)) {
                    statement.setString(1, user.getNom());
                    statement.setString(2, user.getEmail());
                    statement.setString(3, user.getPasswordHash());
                    statement.setInt(4, memberId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int memberId = 0;
                try (PreparedStatement find = connection.prepareStatement(
                        "SELECT membre_id FROM users WHERE id = ?")) {
                    find.setInt(1, id);
                    try (ResultSet result = find.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }
                        memberId = result.getInt("membre_id");
                    }
                }
                try (PreparedStatement remove = connection.prepareStatement(
                        "DELETE FROM users WHERE id = ?")) {
                    remove.setInt(1, id);
                    remove.executeUpdate();
                }
                if (memberId > 0) {
                    try (PreparedStatement removeMember = connection.prepareStatement(
                            "DELETE FROM membres WHERE id = ?")) {
                        removeMember.setInt(1, memberId);
                        removeMember.executeUpdate();
                    }
                }
                connection.commit();
                return true;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    @Override
    public boolean changePassword(int id, String hash) throws SQLException {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE users SET password_hash = ? WHERE id = ?")) {
            statement.setString(1, hash);
            statement.setInt(2, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean changeRole(int id, String role) throws SQLException {
        String sql = "UPDATE users SET user_role = ? WHERE id = ? "
                + "AND (? = 'ADMIN' OR membre_id IS NOT NULL)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role);
            statement.setInt(2, id);
            statement.setString(3, role);
            return statement.executeUpdate() > 0;
        }
    }

    private int getSubscriptionId(Connection connection, String name) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM abonnements WHERE nom = ? AND actif = TRUE")) {
            statement.setString(1, name);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Abonnement introuvable : " + name);
                }
                return result.getInt("id");
            }
        }
    }

    private Utilisateur map(ResultSet result, boolean withPassword) throws SQLException {
        Utilisateur user = new Utilisateur();
        user.setId(result.getInt("id"));
        user.setNom(result.getString("nom"));
        user.setEmail(result.getString("email"));
        user.setRole(result.getString("user_role"));
        user.setMembreId(result.getInt("membre_id"));
        if (withPassword) {
            user.setPasswordHash(result.getString("password_hash"));
        }
        return user;
    }
}
