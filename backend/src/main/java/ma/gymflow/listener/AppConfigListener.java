package ma.gymflow.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Compte les sessions authentifiées pour afficher les utilisateurs actifs. */
@WebListener
public class AppConfigListener implements ServletContextListener, HttpSessionListener {
    private static final Set<String> AUTHENTICATED_SESSIONS = ConcurrentHashMap.newKeySet();

    public static void authenticated(String sessionId) {
        AUTHENTICATED_SESSIONS.add(sessionId);
    }

    public static int activeUsers() {
        return AUTHENTICATED_SESSIONS.size();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        AUTHENTICATED_SESSIONS.remove(event.getSession().getId());
    }

    /** Arrête les ressources JDBC avant le redéploiement de l'application. */
    @Override
    public void contextDestroyed(ServletContextEvent event) {
        stopMysqlCleanupThread(event);
        var drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == getClass().getClassLoader()) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException exception) {
                    event.getServletContext().log("Impossible de libérer le pilote JDBC.", exception);
                }
            }
        }
    }

    private void stopMysqlCleanupThread(ServletContextEvent event) {
        try {
            Class<?> cleanup = Class.forName(
                    "com.mysql.cj.jdbc.AbandonedConnectionCleanupThread", true,
                    getClass().getClassLoader());
            cleanup.getMethod("checkedShutdown").invoke(null);
        } catch (ReflectiveOperationException | LinkageError exception) {
            event.getServletContext().log("Impossible d'arrêter le nettoyage JDBC.", exception);
        }
    }
}
