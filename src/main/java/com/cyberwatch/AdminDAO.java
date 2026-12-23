
package com.cyberwatch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class AdminDAO {

    public enum SecurityLog {
        LOGIN("Login attempts", "login_logs", "attempt_time DESC, log_id DESC",
                "log_id, user_id, entered_username, login_status, failure_reason, source_ip, attempt_time"),
        INCIDENT("Security incidents", "security_incidents", "created_at DESC, incident_id DESC",
                "incident_id, user_id, incident_type, description, source_ip, severity, status, created_at"),
        BLOCK("Account blocks", "blocked_accounts", "blocked_at DESC, block_id DESC",
                "block_id, user_id, reason, blocked_at, expires_at, is_manual");

        public final String title;
        public final List<String> columns;
        private final String query;

        SecurityLog(String title, String table, String order, String fields) {
            this.title = title;
            this.columns = List.of(fields.split(", "));
            this.query = "SELECT " + fields + " FROM " + table
                    + " ORDER BY " + order + " LIMIT ? OFFSET ?";
        }
    }

    public record LogPage(SecurityLog log, int number, List<String[]> rows, boolean hasNext) {}

    public LogPage getSecurityLogs(SecurityLog log, int page) throws SQLException {
        int pageSize = 50;
        List<String[]> rows = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(log.query)) {
            statement.setInt(1, pageSize + 1);
            statement.setLong(2, (page - 1L) * pageSize);
            try (ResultSet result = statement.executeQuery()) {
                while (rows.size() < pageSize && result.next()) {
                    String[] row = new String[log.columns.size()];
                    for (int i = 0; i < row.length; i++) {
                        row[i] = result.getString(i + 1);
                    }
                    rows.add(row);
                }
                return new LogPage(log, page, rows, rows.size() == pageSize && result.next());
            }
        }
    }

    public Map<String, Integer> getDashboardStats()
            throws SQLException {

        Map<String, Integer> stats = new HashMap<>();

        try (Connection connection = DBConnection.getConnection()) {

            stats.put("totalUsers",
                    getCount(connection,
                            "SELECT COUNT(*) FROM users"));

            stats.put("failedLogins",
                    getCount(connection,
                            "SELECT COUNT(*) FROM login_logs "
                            + "WHERE login_status = 'FAILED' "
                            + "AND attempt_time >= NOW() - INTERVAL 24 HOUR"));

            stats.put("openIncidents",
                    getCount(connection,
                            "SELECT COUNT(*) FROM security_incidents "
                            + "WHERE status IN ('OPEN', 'INVESTIGATING')"));

            stats.put("blockedAccounts",
                    getCount(connection,
                            "SELECT COUNT(*) FROM users "
                            + "WHERE account_status = 'BLOCKED'"));
        }

        return stats;
    }

    private int getCount(Connection connection, String query)
            throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(query);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }
        }

        return 0;
    }
}
