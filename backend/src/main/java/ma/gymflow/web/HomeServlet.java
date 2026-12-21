package ma.gymflow.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import ma.gymflow.dao.impl.AbonnementDaoImpl;

/** Charge les abonnements depuis MySQL avant d'afficher la page publique. */
@WebServlet("/accueil")
public class HomeServlet extends HttpServlet {
    private final AbonnementDaoImpl abonnementDao = new AbonnementDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("abonnements", abonnementDao.findAll());
            request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Impossible de charger la page d'accueil.", exception);
        }
    }
}
