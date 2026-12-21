package ma.gymflow.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import ma.gymflow.model.Utilisateur;
import ma.gymflow.model.Membre;

/** Définit les opérations de base de données pour les comptes gestionnaires. */
public interface IUtilisateurDao {
    List<Utilisateur> findAll() throws SQLException;
    Optional<Utilisateur> findByEmail(String email) throws SQLException;
    void create(Utilisateur utilisateur) throws SQLException;
    void createClientAccount(Utilisateur utilisateur, Membre membre) throws SQLException;
    boolean delete(int id) throws SQLException;
    boolean changePassword(int id, String passwordHash) throws SQLException;
    boolean changeRole(int id, String role) throws SQLException;
}
