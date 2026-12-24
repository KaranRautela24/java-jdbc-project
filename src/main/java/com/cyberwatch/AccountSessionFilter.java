package com.cyberwatch;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebFilter({"/dashboard", "/login", "/login.jsp", "/operations"})
public class AccountSessionFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Content-Security-Policy", "frame-ancestors 'none'; base-uri 'none'; form-action 'self'");
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") instanceof Integer id) {
            try {
                if (!Ops.valid(id, (String) session.getAttribute("deviceToken"))
                        || !AccountManager.active(id, (String) session.getAttribute("role"))) {
                    session.invalidate();
                }
            } catch (SQLException e) {
                throw new ServletException("Unable to verify session.", e);
            }
        }
        chain.doFilter(request, response);
    }
}
