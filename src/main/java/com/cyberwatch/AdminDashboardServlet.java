
package com.cyberwatch;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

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
                !(session.getAttribute("userId") instanceof Integer admin)) {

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

        String result = request.getParameter("result");
        if (result != null) {
            request.setAttribute("accountMessage", switch (result) {
                case "blocked" -> "Account blocked.";
                case "deleted" -> "Account permanently deleted.";
                case "invalid" -> "Check the username or duration and try again.";
                default -> "Could not save the change. Check the duration and refresh the page.";
            });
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

        try {
            request.setAttribute("accounts", AccountManager.list(admin));
            request.setAttribute("logPage", adminDAO.getSecurityLogs(log, page));
            request.setAttribute("stats", adminDAO.getDashboardStats());

            request.getRequestDispatcher("/dashboard.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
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
        } catch (SQLException e) {
            log("Account change failed", e);
            result = "failed";
        }
        response.sendRedirect(request.getContextPath() + "/dashboard?result=" + result + "#accounts");
    }
}
