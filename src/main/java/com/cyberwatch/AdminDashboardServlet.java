
package com.cyberwatch;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

@WebServlet("/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check whether the user is logged in
        if (session == null ||
                session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        // Only administrators can access this dashboard
        String role = (String) session.getAttribute("role");

        if (!"ADMIN".equals(role)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You are not authorized to access this page.");
            return;
        }

        try {
            Map<String, Integer> stats =
                    adminDAO.getDashboardStats();

            request.setAttribute("totalUsers",
                    stats.get("totalUsers"));

            request.setAttribute("failedLogins",
                    stats.get("failedLogins"));

            request.setAttribute("openIncidents",
                    stats.get("openIncidents"));

            request.setAttribute("blockedAccounts",
                    stats.get("blockedAccounts"));

            request.getRequestDispatcher("/dashboard.jsp")
                    .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(
                    "Unable to load admin dashboard.", e);
        }
    }
}
