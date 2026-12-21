package ma.gymflow.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import ma.gymflow.dao.impl.UtilisateurDaoImpl;
import ma.gymflow.dao.impl.MembreDaoImpl;
import ma.gymflow.listener.AppConfigListener;
import ma.gymflow.metier.UtilisateurService;
import ma.gymflow.metier.InscriptionService;
import ma.gymflow.metier.MembreService;
import ma.gymflow.model.Membre;
import ma.gymflow.model.Utilisateur;

/** Contrôleur MVC de la connexion et de la déconnexion. */
@WebServlet(urlPatterns = {"/login", "/logout", "/inscription"})
public class AuthServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AuthServlet.class.getName());
    private final UtilisateurDaoImpl utilisateurDao = new UtilisateurDaoImpl();
    private final UtilisateurService service = new UtilisateurService(utilisateurDao);
    private final InscriptionService inscription = new InscriptionService(
            utilisateurDao, new MembreService(new MembreDaoImpl()));

    /** Affiche le formulaire de connexion ou redirige un utilisateur déjà connecté. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            response.sendRedirect(request.getContextPath() + destination(session));
            return;
        }
        boolean register = "/inscription".equals(request.getServletPath());
        String page = register ? "inscription.jsp" : "login.jsp";
        if (register) {
            loadAbonnements(request);
        }
        request.getRequestDispatcher("/WEB-INF/views/" + page).forward(request, response);
    }

    /** Vérifie le compte puis crée une session HTTP authentifiée. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if ("/logout".equals(request.getServletPath())) {
            logout(request, response);
            return;
        }
        if ("/inscription".equals(request.getServletPath())) {
            registerClient(request, response);
            return;
        }
        try {
            Optional<Utilisateur> utilisateur = service.authenticate(
                    request.getParameter("email"), request.getParameter("password"));
            if (utilisateur.isEmpty()) {
                request.setAttribute("error", "E-mail ou mot de passe incorrect.");
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            ouvrirSession(request, utilisateur.get());
            response.sendRedirect(request.getContextPath() + destination(utilisateur.get()));
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "La connexion à la base de données a échoué.", exception);
            request.setAttribute("error", "Base de données indisponible.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
        }
    }

    private void registerClient(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Membre membre = new Membre();
        membre.setNom(request.getParameter("nom"));
        membre.setPrenom(request.getParameter("prenom"));
        membre.setEmail(request.getParameter("email"));
        membre.setTelephone(request.getParameter("telephone"));
        membre.setSexe(request.getParameter("sexe"));
        membre.setForfait(request.getParameter("abonnement"));
        membre.setStatut("Actif");

        try {
            List<String> errors = inscription.register(membre, request.getParameter("password"),
                    request.getParameter("confirmation"));
            if (!errors.isEmpty()) {
                request.setAttribute("errors", errors);
                request.setAttribute("membre", membre);
                loadAbonnements(request);
                request.getRequestDispatcher("/WEB-INF/views/inscription.jsp")
                        .forward(request, response);
                return;
            }
            Optional<Utilisateur> user = service.authenticate(
                    membre.getEmail(), request.getParameter("password"));
            if (user.isEmpty()) {
                throw new ServletException("Le compte créé n'a pas pu être authentifié.");
            }
            ouvrirSession(request, user.get());
            response.sendRedirect(request.getContextPath() + "/client");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Échec de l'inscription.", exception);
            request.setAttribute("membre", membre);
            request.setAttribute("errors", List.of(
                    "Inscription impossible. Vérifiez les données et la base de données."));
            loadAbonnements(request);
            request.getRequestDispatcher("/WEB-INF/views/inscription.jsp")
                    .forward(request, response);
        }
    }

    private void loadAbonnements(HttpServletRequest request) throws ServletException {
        try {
            request.setAttribute("abonnements",
                    new ma.gymflow.dao.impl.AbonnementDaoImpl().findAll());
            String choix = request.getParameter("abonnement");
            if (choix == null) {
                choix = request.getParameter("selectedAbonnement");
            }
            request.setAttribute("selectedAbonnement", choix);
        } catch (SQLException exception) {
            throw new ServletException("Impossible de charger les abonnements.", exception);
        }
    }

    /** Renouvelle l'identifiant de session après une connexion réussie. */
    private void ouvrirSession(HttpServletRequest request, Utilisateur utilisateur) {
        HttpSession ancienneSession = request.getSession(false);
        if (ancienneSession != null) {
            ancienneSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(30 * 60);
        session.setAttribute("userId", utilisateur.getId());
        session.setAttribute("userName", utilisateur.getNom());
        session.setAttribute("userEmail", utilisateur.getEmail());
        session.setAttribute("userRole", utilisateur.getRole());
        session.setAttribute("membreId", utilisateur.getMembreId());
        AppConfigListener.authenticated(session.getId());
    }

    private String destination(HttpSession session) {
        return "CLIENT".equals(session.getAttribute("userRole")) ? "/client" : "/admin";
    }

    private String destination(Utilisateur user) {
        return "CLIENT".equals(user.getRole()) ? "/client" : "/admin";
    }

    /** Ferme la session et retourne à la page de connexion. */
    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
