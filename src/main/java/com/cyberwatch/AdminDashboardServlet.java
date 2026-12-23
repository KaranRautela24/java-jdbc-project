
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

        AdminDAO.SecurityLog log;
        int page;
        try {
            String type = request.getParameter("log");
            String number = request.getParameter("page");
            log = type == null ? AdminDAO.SecurityLog.LOGIN : AdminDAO.SecurityLog.valueOf(type);
            page = number == null ? 1 : Integer.parseInt(number);
            if (page < 1) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException invalid) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid log or page.");
            return;
        }

        response.setHeader("Cache-Control", "no-store");
        try {
            request.setAttribute("accounts", AccountManager.list((int) session.getAttribute("userId")));
            request.setAttribute("logPage", adminDAO.getSecurityLogs(log, page));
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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))
                || !(session.getAttribute("userId") instanceof Integer admin)
                || !(session.getAttribute("logoutToken") instanceof String token)
                || !token.equals(request.getParameter("token"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String result;
        try {
            String action = request.getParameter("action");
            AccountManager.change(admin, Integer.parseInt(request.getParameter("target")),
                    action, request.getParameter("value"), request.getParameter("unit"));
            result = "delete".equals(action) ? "deleted" : "blocked";
        } catch (SecurityException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        } catch (IllegalArgumentException e) {
            result = "invalid";
        } catch (java.sql.SQLException e) {
            log("Account change failed", e);
            result = "failed";
        }
        response.sendRedirect(request.getContextPath() + "/dashboard?result=" + result + "#accounts");
    }
}
