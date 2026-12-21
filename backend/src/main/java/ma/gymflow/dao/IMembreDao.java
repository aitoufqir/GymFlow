package ma.gymflow.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import ma.gymflow.model.Membre;

/** Définit les opérations JDBC pour les adhérents. */
public interface IMembreDao {
    List<Membre> findAll(String keyword) throws SQLException;

    Optional<Membre> findById(int id) throws SQLException;

    Optional<Membre> findByEmail(String email) throws SQLException;

    int create(Membre membre) throws SQLException;

    boolean update(Membre membre) throws SQLException;

    boolean updateClientProfile(Membre membre) throws SQLException;

    boolean delete(int id) throws SQLException;

    int countAll() throws SQLException;

    int countActive() throws SQLException;

    int countNew() throws SQLException;
}
