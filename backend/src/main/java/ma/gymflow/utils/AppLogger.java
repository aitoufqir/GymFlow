package ma.gymflow.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.logging.Handler;
import java.util.logging.Logger;

/** Ajoute chaque action au fichier de journal sans garder le fichier verrouillé. */
public final class AppLogger {
    private static final Logger LOGGER = Logger.getLogger("ma.gymflow.actions");
    private static final Path LOG_FILE = Path.of(
            System.getProperty("catalina.base", "."), "logs", "gymflow-actions.log");

    static {
        // Ferme un ancien FileHandler resté ouvert après un redéploiement sur Windows.
        for (Handler handler : LOGGER.getHandlers()) {
            LOGGER.removeHandler(handler);
            handler.close();
        }
        LOGGER.setUseParentHandlers(false);
        try {
            Files.createDirectories(LOG_FILE.getParent());
        } catch (IOException exception) {
            LOGGER.warning("Impossible de créer le dossier du journal : " + exception.getMessage());
        }
    }

    private AppLogger() {
    }

    /** Enregistre la date, l'utilisateur, l'action et l'URL demandée. */
    public static synchronized void log(String user, String action, String url) {
        String safeUser = user == null || user.isBlank()
                ? "inconnu" : user.replaceAll("[\\r\\n|]", " ");
        String safeAction = action == null ? "ACTION" : action.replaceAll("[\\r\\n|]", " ");
        String safeUrl = url == null ? "-" : url.replaceAll("[\\r\\n|]", " ");
        String line = Instant.now() + " | utilisateur=" + safeUser
                + " | action=" + safeAction + " | url=" + safeUrl
                + System.lineSeparator();
        try {
            Files.writeString(LOG_FILE, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            LOGGER.warning("Impossible d'écrire dans le journal : " + exception.getMessage());
        }
    }
}
