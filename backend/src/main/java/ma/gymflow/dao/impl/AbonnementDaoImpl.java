package ma.gymflow.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ma.gymflow.dao.IAbonnementDao;
import ma.gymflow.model.Abonnement;
import ma.gymflow.utils.SingletonConnection;

/** Lit les abonnements actifs disponibles. */
public class AbonnementDaoImpl implements IAbonnementDao {
    @Override
    public List<Abonnement> findAll() throws SQLException {
        String sql = "SELECT id, nom, duree_mois, prix FROM abonnements "
                + "WHERE actif = TRUE ORDER BY duree_mois";
        List<Abonnement> plans = new ArrayList<>();
        try (Connection connection = SingletonConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Abonnement plan = new Abonnement();
                plan.setId(result.getInt("id"));
                plan.setNom(result.getString("nom"));
                plan.setDureeMois(result.getInt("duree_mois"));
                plan.setPrix(result.getBigDecimal("prix"));
                plans.add(plan);
            }
        }
        return plans;
    }
}
