package ma.gymflow.filters;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import ma.gymflow.utils.AppLogger;

/** Protège les pages MVC et journalise les actions publiques et authentifiées. */
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getServletPath();
        String initialUser = userForLog(httpRequest);

        if (isPublicPath(path)) {
            try {
                chain.doFilter(request, response);
            } finally {
                String user = "/logout".equals(path) ? initialUser : userForLog(httpRequest);
                logAction(httpRequest, user, describeAction(httpRequest));
            }
            return;
        }

        var session = httpRequest.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            logAction(httpRequest, userForLog(httpRequest), "ACCES_REFUSE");
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        String role = String.valueOf(session.getAttribute("userRole"));
        boolean adminPage = path.startsWith("/admin") || path.startsWith("/membres")
                || path.startsWith("/utilisateurs");
        boolean clientPage = path.startsWith("/client");
        if ("CLIENT".equals(role) && adminPage) {
            logAction(httpRequest, String.valueOf(session.getAttribute("userEmail")),
                    "ACCES_REFUSE_ROLE");
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/client");
            return;
        }
        if ("ADMIN".equals(role) && clientPage) {
            logAction(httpRequest, String.valueOf(session.getAttribute("userEmail")),
                    "ACCES_REFUSE_ROLE");
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/admin");
            return;
        }
        if (!"ADMIN".equals(role) && !"CLIENT".equals(role)) {
            session.invalidate();
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        try {
            chain.doFilter(request, response);
        } finally {
            logAction(httpRequest, userForLog(httpRequest), describeAction(httpRequest));
        }
    }

    private boolean isPublicPath(String path) {
        return "/accueil".equals(path) || "/login".equals(path)
                || "/logout".equals(path) || "/inscription".equals(path);
    }

    private String userForLog(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null && session.getAttribute("userEmail") != null) {
            return session.getAttribute("userEmail").toString();
        }
        String path = request.getServletPath();
        if (("/login".equals(path) || "/inscription".equals(path))
                && request.getParameter("email") != null
                && !request.getParameter("email").isBlank()) {
            return request.getParameter("email").trim();
        }
        return "visiteur";
    }

    private void logAction(HttpServletRequest request, String user, String action) {
        String query = request.getQueryString();
        String url = request.getRequestURI() + (query == null ? "" : "?" + query);
        AppLogger.log(user, action, url);
    }

    private String describeAction(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();

        if ("/accueil".equals(path)) {
            return "AFFICHAGE_ACCUEIL";
        }
        if ("/login".equals(path)) {
            if ("GET".equals(method)) {
                return "AFFICHAGE_CONNEXION";
            }
            var session = request.getSession(false);
            return session != null && session.getAttribute("userId") != null
                    ? "CONNEXION" : "ECHEC_CONNEXION";
        }
        if ("/inscription".equals(path)) {
            if ("GET".equals(method)) {
                return "AFFICHAGE_INSCRIPTION";
            }
            var session = request.getSession(false);
            return session != null && session.getAttribute("userId") != null
                    ? "INSCRIPTION_CLIENT" : "ECHEC_INSCRIPTION";
        }
        if ("/logout".equals(path)) {
            return "POST".equals(method) ? "DECONNEXION" : "DEMANDE_DECONNEXION";
        }

        if ("POST".equals(method) && "/membres".equals(path)) {
            if ("supprimer".equals(request.getParameter("action"))) {
                return "SUPPRESSION_ADHERENT";
            }
            return positiveId(request.getParameter("id"))
                    ? "MODIFICATION_ADHERENT"
                    : "AJOUT_ADHERENT";
        }

        if ("POST".equals(method) && "/utilisateurs".equals(path)) {
            return switch (String.valueOf(request.getParameter("action"))) {
                case "creer" -> "AJOUT_UTILISATEUR";
                case "supprimer" -> "SUPPRESSION_UTILISATEUR";
                case "motdepasse" -> "MODIFICATION_MOT_DE_PASSE";
                default -> "GESTION_UTILISATEURS";
            };
        }

        if ("GET".equals(method) && "/membres".equals(path)) {
            return switch (String.valueOf(request.getPathInfo())) {
                case "/nouveau" -> "FORMULAIRE_AJOUT_ADHERENT";
                case "/modifier" -> "FORMULAIRE_MODIFICATION_ADHERENT";
                case "/details" -> "CONSULTATION_ADHERENT";
                default -> request.getParameter("q") == null
                        ? "LISTE_ADHERENTS"
                        : "RECHERCHE_ADHERENTS";
            };
        }

        if ("GET".equals(method) && "/utilisateurs".equals(path)) {
            return "CONSULTATION_UTILISATEURS";
        }

        if (path.startsWith("/client")) {
            return "ACCES_ESPACE_CLIENT";
        }
        if (path.startsWith("/admin")) {
            return "CONSULTATION_DASHBOARD_ADMIN";
        }

        return method + "_PAGE";
    }

    private boolean positiveId(String value) {
        try {
            return Integer.parseInt(value) > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
