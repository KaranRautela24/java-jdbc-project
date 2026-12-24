package com.cyberwatch;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.DriverManager;
import java.sql.SQLException;

@WebListener
public class DatabaseLifecycle implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent event) {
        DBConnection.shutdown();
        // Shared drivers belong to the container and may serve other applications.
        ClassLoader owner = DatabaseLifecycle.class.getClassLoader();
        if (AbandonedConnectionCleanupThread.class.getClassLoader() == owner) {
            AbandonedConnectionCleanupThread.checkedShutdown();
        }
        for (var driver : DriverManager.drivers().toList()) {
            if (driver.getClass().getClassLoader() == owner) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    event.getServletContext().log("Unable to unregister JDBC driver", e);
                }
            }
        }
    }
}
