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
import ma.gymflow.metier.MembreService;
import ma.gymflow.model.Membre;

/** Espace privé d'un membre connecté. */
@WebServlet("/client/*")
public class ClientServlet extends HttpServlet {
    private final MembreService membres = new MembreService(new MembreDaoImpl());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Membre membre = loadMember(request, response);
        if (membre == null) {
            return;
        }
        String path = request.getPathInfo();
        if ("/profil".equals(path)) {
            request.setAttribute("pageTitle", "Mon profil");
            request.setAttribute("membre", membre);
            request.getRequestDispatcher("/WEB-INF/views/client-profil.jsp").forward(request, response);
            return;
        }
        if ("/abonnement".equals(path)) {
            request.setAttribute("pageTitle", "Mon abonnement");
            request.setAttribute("membre", membre);
            request.getRequestDispatcher("/WEB-INF/views/client-abonnement.jsp")
                    .forward(request, response);
            return;
        }
        request.setAttribute("pageTitle", "Mon espace");
        request.setAttribute("membre", membre);
        request.getRequestDispatcher("/WEB-INF/views/client-dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Membre current = loadMember(request, response);
        if (current == null) {
            return;
        }
        current.setPrenom(request.getParameter("prenom"));
        current.setNom(request.getParameter("nom"));
        current.setEmail(request.getParameter("email"));
        current.setTelephone(request.getParameter("telephone"));
        current.setSexe(request.getParameter("sexe"));
        try {
            List<String> errors = membres.updateClientProfile(current);
            if (!errors.isEmpty()) {
                request.setAttribute("errors", errors);
                request.setAttribute("membre", current);
                request.setAttribute("pageTitle", "Mon profil");
                request.getRequestDispatcher("/WEB-INF/views/client-profil.jsp")
                        .forward(request, response);
                return;
            }
            request.getSession().setAttribute("userName", current.getPrenom());
            request.getSession().setAttribute("userNotice", "Votre profil a été mis à jour.");
            response.sendRedirect(request.getContextPath() + "/client/profil");
        } catch (SQLException exception) {
            throw new ServletException("Impossible de modifier le profil.", exception);
        }
    }

    private Membre loadMember(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Object id = request.getSession().getAttribute("membreId");
        if (!(id instanceof Integer) || (Integer) id < 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        try {
            Membre membre = membres.findById((Integer) id).orElse(null);
            if (membre == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
            return membre;
        } catch (SQLException exception) {
            throw new ServletException("Impossible de charger le profil.", exception);
        }
    }
}
