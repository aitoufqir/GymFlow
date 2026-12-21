package ma.gymflow.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centralise la configuration JDBC et crée une connexion MySQL par opération. */
public final class SingletonConnection {
    private static final SingletonConnection INSTANCE = new SingletonConnection();

    private final String url;
    private final String user;
    private final String password;

    private SingletonConnection() {
        String defaultUrl = "jdbc:mysql://localhost:3307/gymflow_db"
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        // Les variables GYMFLOW_DB_* permettent de remplacer la configuration locale.
        url = env("GYMFLOW_DB_URL", defaultUrl);
        user = env("GYMFLOW_DB_USER", "root");
        password = env("GYMFLOW_DB_PASSWORD", "");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public static SingletonConnection getInstance() {
        return INSTANCE;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }
}
