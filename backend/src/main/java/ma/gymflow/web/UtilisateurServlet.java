package ma.gymflow.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import ma.gymflow.dao.impl.UtilisateurDaoImpl;
import ma.gymflow.listener.AppConfigListener;
import ma.gymflow.metier.UtilisateurService;

/** Contrôleur MVC de la gestion des comptes gestionnaires. */
@WebServlet("/utilisateurs")
public class UtilisateurServlet extends HttpServlet {
    private final UtilisateurService service = new UtilisateurService(new UtilisateurDaoImpl());

    /** Affiche la liste des comptes et le nombre de sessions ouvertes. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("users", service.findAll());
            request.setAttribute("activeUsers", AppConfigListener.activeUsers());
            request.getRequestDispatcher("/WEB-INF/views/utilisateurs.jsp")
                    .forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Impossible de charger les comptes gestionnaires.", exception);
        }
    }

    /** Traite la création, la suppression et le changement de mot de passe. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String message;

        try {
            if ("creer".equals(action)) {
                message = service.create(request.getParameter("nom"), request.getParameter("email"),
                        request.getParameter("password"));
                if (message == null) {
                    message = "Le compte gestionnaire a été créé.";
                }
            } else if ("supprimer".equals(action)) {
                int id = parseId(request.getParameter("id"));
                Object currentUserId = request.getSession().getAttribute("userId");
                if (currentUserId instanceof Integer && ((Integer) currentUserId) == id) {
                    message = "Vous ne pouvez pas supprimer votre propre compte.";
                } else {
                    message = service.delete(id)
                            ? "Le compte gestionnaire a été supprimé."
                            : "Le compte demandé est introuvable.";
                }
            } else if ("motdepasse".equals(action)) {
                int id = parseId(request.getParameter("id"));
                message = service.changePassword(id, request.getParameter("password"))
                        ? "Le mot de passe a été modifié."
                        : "Vérifiez l'identifiant et le mot de passe (8 caractères minimum).";
            } else if ("role".equals(action)) {
                int id = parseId(request.getParameter("id"));
                String role = request.getParameter("role");
                Object currentId = request.getSession().getAttribute("userId");
                if (currentId instanceof Integer && (Integer) currentId == id
                        && "CLIENT".equals(role)) {
                    message = "Vous ne pouvez pas retirer votre propre accès administrateur.";
                } else {
                    message = service.changeRole(id, role)
                            ? "Le rôle a été modifié."
                            : "Ce compte ne peut pas recevoir ce rôle.";
                }
            } else {
                message = "Action inconnue.";
            }
        } catch (SQLException exception) {
            getServletContext().log("Erreur SQL pendant la gestion des comptes.", exception);
            message = "Opération impossible : vérifiez l'e-mail ou la connexion à la base.";
        }

        request.getSession().setAttribute("userNotice", message);
        response.sendRedirect(request.getContextPath() + "/utilisateurs");
    }

    /** Convertit un identifiant invalide en zéro pour le refuser dans le service. */
    private int parseId(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
