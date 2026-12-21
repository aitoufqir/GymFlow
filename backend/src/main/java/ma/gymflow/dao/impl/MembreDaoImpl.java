package ma.gymflow.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ma.gymflow.dao.IMembreDao;
import ma.gymflow.model.Membre;
import ma.gymflow.utils.SingletonConnection;

public class MembreDaoImpl implements IMembreDao {
    private final SingletonConnection database = SingletonConnection.getInstance();

    @Override
    public List<Membre> findAll(String keyword) throws SQLException {
        boolean rechercheActive = keyword != null && !keyword.isBlank();
        String sql = "SELECT m.*, a.nom AS abonnement_nom, a.duree_mois AS abonnement_duree, "
                + "a.prix AS abonnement_prix FROM membres m "
                + "LEFT JOIN abonnements a ON a.id = m.abonnement_id";
        if (rechercheActive) {
            sql += " WHERE m.nom LIKE ? OR m.prenom LIKE ? OR m.email LIKE ? OR m.telephone LIKE ?";
        }
        sql += " ORDER BY m.nom, m.prenom";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (rechercheActive) {
                String valeurRecherchee = "%" + keyword.trim() + "%";
                for (int index = 1; index <= 4; index++) {
                    statement.setString(index, valeurRecherchee);
                }
            }

            List<Membre> membres = new ArrayList<>();
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    membres.add(map(result));
                }
            }
            return membres;
        }
    }

    @Override
    public Optional<Membre> findById(int id) throws SQLException {
        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement("SELECT m.*, a.nom AS abonnement_nom, "
                             + "a.duree_mois AS abonnement_duree, a.prix AS abonnement_prix "
                             + "FROM membres m LEFT JOIN abonnements a ON a.id = m.abonnement_id "
                             + "WHERE m.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<Membre> findByEmail(String email) throws SQLException {
        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement("SELECT m.*, a.nom AS abonnement_nom, "
                             + "a.duree_mois AS abonnement_duree, a.prix AS abonnement_prix "
                             + "FROM membres m LEFT JOIN abonnements a ON a.id = m.abonnement_id "
                             + "WHERE m.email = ?")) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    @Override
    public int create(Membre membre) throws SQLException {
        String sql = "INSERT INTO membres(nom, prenom, email, telephone, sexe, forfait, "
                + "abonnement_id, statut) VALUES (?, ?, ?, ?, ?, 'Starter', ?, ?)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            remplirParametres(statement, membre);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("MySQL n'a pas retourné l'identifiant du nouvel adhérent.");
                }
                return keys.getInt(1);
            }
        }
    }

    @Override
    public boolean update(Membre membre) throws SQLException {
        String sql = "UPDATE membres SET nom = ?, prenom = ?, email = ?, telephone = ?, "
                + "sexe = ?, abonnement_id = ?, statut = ? WHERE id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            remplirParametres(statement, membre);
            statement.setInt(8, membre.getId());
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateClientProfile(Membre membre) throws SQLException {
        String memberSql = "UPDATE membres SET nom = ?, prenom = ?, email = ?, telephone = ?, "
                + "sexe = ? WHERE id = ?";
        String userSql = "UPDATE users SET nom = ?, email = ? WHERE membre_id = ? AND user_role = 'CLIENT'";
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement memberStatement = connection.prepareStatement(memberSql);
                 PreparedStatement userStatement = connection.prepareStatement(userSql)) {
                memberStatement.setString(1, membre.getNom());
                memberStatement.setString(2, membre.getPrenom());
                memberStatement.setString(3, membre.getEmail());
                memberStatement.setString(4, membre.getTelephone());
                memberStatement.setString(5, membre.getSexe());
                memberStatement.setInt(6, membre.getId());
                if (memberStatement.executeUpdate() == 0) {
                    connection.rollback();
                    return false;
                }

                userStatement.setString(1, membre.getPrenom() + " " + membre.getNom());
                userStatement.setString(2, membre.getEmail());
                userStatement.setInt(3, membre.getId());
                if (userStatement.executeUpdate() == 0) {
                    connection.rollback();
                    return false;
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
    public boolean delete(int id) throws SQLException {
        try (Connection connection = database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement("DELETE FROM membres WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public int countAll() throws SQLException {
        return count("SELECT COUNT(*) FROM membres");
    }

    @Override
    public int countActive() throws SQLException {
        return count("SELECT COUNT(*) FROM membres WHERE statut = 'Actif'");
    }

    @Override
    public int countNew() throws SQLException {
        return count("SELECT COUNT(*) FROM membres "
                + "WHERE date_inscription >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)");
    }

    private int count(String sql) throws SQLException {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private void remplirParametres(PreparedStatement statement, Membre membre)
            throws SQLException {
        statement.setString(1, membre.getNom());
        statement.setString(2, membre.getPrenom());
        statement.setString(3, membre.getEmail());
        statement.setString(4, membre.getTelephone());
        statement.setString(5, membre.getSexe());
        statement.setInt(6, subscriptionId(membre.getForfait()));
        statement.setString(7, membre.getStatut());
    }

    private int subscriptionId(String name) throws SQLException {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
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

    private Membre map(ResultSet result) throws SQLException {
        Membre membre = new Membre();
        membre.setId(result.getInt("id"));
        membre.setNom(result.getString("nom"));
        membre.setPrenom(result.getString("prenom"));
        membre.setEmail(result.getString("email"));
        membre.setTelephone(result.getString("telephone"));
        String abonnement = result.getString("abonnement_nom");
        membre.setForfait(abonnement == null ? "Mensuel" : abonnement);
        membre.setAbonnementDureeMois(result.getInt("abonnement_duree"));
        membre.setAbonnementPrix(result.getBigDecimal("abonnement_prix"));
        membre.setSexe(result.getString("sexe"));
        membre.setDateInscription(result.getDate("date_inscription").toLocalDate());
        membre.setStatut(result.getString("statut"));
        return membre;
    }
}
