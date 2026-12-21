package ma.gymflow.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import ma.gymflow.dao.impl.MembreDaoImpl;
import ma.gymflow.listener.AppConfigListener;

/** Prépare les statistiques réelles pour le tableau de bord administrateur. */
@WebServlet("/admin")
public class AdminDashboardServlet extends HttpServlet {
    private final MembreDaoImpl membres = new MembreDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("totalMembers", membres.countAll());
            request.setAttribute("activeMembers", membres.countActive());
            request.setAttribute("newMembers", membres.countNew());
            request.setAttribute("activeUsers", AppConfigListener.activeUsers());
            request.setAttribute("pageTitle", "Tableau de bord");
            request.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp")
                    .forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Impossible de charger les statistiques.", exception);
        }
    }
}
