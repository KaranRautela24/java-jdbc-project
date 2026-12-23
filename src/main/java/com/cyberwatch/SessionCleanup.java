package com.cyberwatch;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.*;
import java.sql.SQLException;

@WebListener
public class SessionCleanup implements HttpSessionListener {
    @Override public void sessionDestroyed(HttpSessionEvent event) {
        String token = (String) event.getSession().getAttribute("deviceToken");
        if (token != null) {
            try { Ops.logout(token); }
            catch (SQLException e) { event.getSession().getServletContext().log("Session cleanup failed", e); }
        }
    }
}
