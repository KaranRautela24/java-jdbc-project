
package com.cyberwatch;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        if (session != null && "ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher("/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        AuthService authService = new AuthService();

        User user = authService.login(username, password, request.getRemoteAddr(), request.getHeader("User-Agent"));

        if (user != null) {

            // Create a fresh session after successful login
            HttpSession oldSession = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true);

            session.setAttribute("deviceToken", authService.deviceToken());
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            session.setAttribute("logoutToken", java.util.UUID.randomUUID().toString());

            response.sendRedirect(
                    request.getContextPath() + ("ADMIN".equals(user.getRole()) ? "/dashboard" : "/login"));

        } else {

            request.setAttribute(
                    "error", authService.getLastMessage());

            request.getRequestDispatcher("/login.jsp")
                    .forward(request, response);
        }
    }
}
