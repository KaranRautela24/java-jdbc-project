package com.cyberwatch;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/cyberwatch_db";

    public static Connection getConnection() throws SQLException {
        Properties settings = new Properties();
        Path file = Path.of(System.getenv().getOrDefault("CYBERWATCH_CONFIG",
                System.getProperty("user.home") + "/CyberWatch/config.properties"));
        if (Files.exists(file)) {
            try (var reader = Files.newBufferedReader(file)) {
                settings.load(reader);
            } catch (IOException e) {
                throw new SQLException("Could not read database configuration.", e);
            }
        }
        String url = System.getenv().getOrDefault("CYBERWATCH_DB_URL",
                settings.getProperty("db.url", DEFAULT_URL));
        String user = System.getenv().getOrDefault("CYBERWATCH_DB_USER", settings.getProperty("db.user"));
        String password = System.getenv().getOrDefault("CYBERWATCH_DB_PASSWORD", settings.getProperty("db.password"));
        if (user == null || password == null) {
            throw new SQLException("Configure CyberWatch database credentials as described in OPERATIONS.md.");
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found!", e);
        }
        return DriverManager.getConnection(url, user, password);
    }
}
