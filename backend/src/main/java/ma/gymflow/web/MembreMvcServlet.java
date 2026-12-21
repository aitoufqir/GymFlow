package ma.gymflow.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import ma.gymflow.dao.impl.MembreDaoImpl;
import ma.gymflow.dao.impl.AbonnementDaoImpl;
import ma.gymflow.metier.MembreService;
import ma.gymflow.model.Membre;

/** Contrôleur MVC des pages de gestion des adhérents. */
@WebServlet("/membres/*")
public class MembreMvcServlet extends HttpServlet {
    private final MembreService service = new MembreService(new MembreDaoImpl());
    private final AbonnementDaoImpl abonnementDao = new AbonnementDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null) {
            path = "/";
        }

        try {
            switch (path) {
                case "/nouveau" -> showForm(request, response, new Membre());
                case "/modifier" -> loadForm(request, response);
                case "/details" -> showDetails(request, response);
                case "/supprimer" -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                default -> showList(request, response);
            }
        } catch (SQLException exception) {
            throw new ServletException("Erreur lors de l'accès aux adhérents", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        try {
            if ("supprimer".equals(request.getParameter("action"))) {
                int id = parseId(request);
                if (id > 0) {
                    service.delete(id);
                }
                response.sendRedirect(request.getContextPath() + "/membres");
                return;
            }

            Membre membre = readForm(request);
            List<String> erreurs = service.save(membre);
            if (!erreurs.isEmpty()) {
                request.setAttribute("errors", erreurs);
                request.setAttribute("membre", membre);
                request.setAttribute("abonnements", abonnementDao.findAll());
                request.getRequestDispatcher("/WEB-INF/views/membre-form.jsp")
                        .forward(request, response);
                return;
            }

            response.sendRedirect(request.getContextPath() + "/membres");
        } catch (SQLException exception) {
            throw new ServletException("Impossible d'enregistrer l'adhérent", exception);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String recherche = request.getParameter("q");
        var membres = service.findAll(recherche);
        request.setAttribute("membres", membres);
        request.setAttribute("total", membres.size());
        request.setAttribute("q", recherche);
        request.getRequestDispatcher("/WEB-INF/views/membres.jsp").forward(request, response);
    }

    private void loadForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        var membre = service.findById(parseId(request));
        if (membre.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        showForm(request, response, membre.get());
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Membre membre)
            throws SQLException, ServletException, IOException {
        request.setAttribute("membre", membre);
        request.setAttribute("abonnements", abonnementDao.findAll());
        request.getRequestDispatcher("/WEB-INF/views/membre-form.jsp").forward(request, response);
    }

    private void showDetails(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        var membre = service.findById(parseId(request));
        if (membre.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("membre", membre.get());
        request.getRequestDispatcher("/WEB-INF/views/details-membre.jsp")
                .forward(request, response);
    }

    private int parseId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private Membre readForm(HttpServletRequest request) {
        Membre membre = new Membre();
        try {
            membre.setId(Integer.parseInt(request.getParameter("id")));
        } catch (NumberFormatException ignored) {
            // Un formulaire de création ne contient pas d'identifiant.
        }

        membre.setNom(request.getParameter("nom"));
        membre.setPrenom(request.getParameter("prenom"));
        membre.setEmail(request.getParameter("email"));
        membre.setTelephone(request.getParameter("telephone"));
        membre.setSexe(request.getParameter("sexe"));
        membre.setForfait(request.getParameter("forfait"));
        membre.setStatut(request.getParameter("statut"));
        return membre;
    }
}
