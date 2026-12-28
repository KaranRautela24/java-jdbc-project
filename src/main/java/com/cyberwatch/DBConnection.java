package com.cyberwatch;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/cyberwatch_db";

    private static HikariDataSource pool;
    private static boolean closed;

    public static Connection getConnection() throws SQLException {
        return dataSource().getConnection();
    }

    static synchronized void shutdown() {
        closed = true;
        if (pool != null) pool.close();
    }

    private static synchronized HikariDataSource dataSource() throws SQLException {
        if (closed) throw new SQLException("Database pool is closed.");
        if (pool != null) return pool;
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
        HikariDataSource source = new HikariDataSource();
        // Tomcat can initialize DriverManager before the web application's jars are visible.
        source.setDriverClassName("com.mysql.cj.jdbc.Driver");
        source.setJdbcUrl(url);
        source.setUsername(user);
        source.setPassword(password);
        source.setMaximumPoolSize(10);
        source.setMinimumIdle(1);
        source.setConnectionTimeout(10000);
        source.setInitializationFailTimeout(-1);
        pool = source;
        return pool;
    }
}
