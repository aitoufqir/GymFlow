package ma.gymflow.dao;

import java.sql.SQLException;
import java.util.List;
import ma.gymflow.model.Abonnement;

/** Lecture des offres stockées dans MySQL. */
public interface IAbonnementDao {
    List<Abonnement> findAll() throws SQLException;
}
