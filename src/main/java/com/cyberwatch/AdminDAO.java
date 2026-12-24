
package com.cyberwatch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

    public record DashboardStats(long totalUsers, long failedLogins, long openIncidents,
                                 long blockedAccounts) {}

    public DashboardStats getDashboardStats() throws SQLException {
        String sql = """
                SELECT COUNT(*),
                       (SELECT COUNT(*) FROM login_logs WHERE login_status = 'FAILED'
                        AND attempt_time >= NOW() - INTERVAL 24 HOUR),
                       (SELECT COUNT(*) FROM security_incidents WHERE status IN ('OPEN', 'INVESTIGATING')),
                       COUNT(CASE WHEN account_status = 'BLOCKED' THEN 1 END)
                FROM users
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (!result.next()) throw new SQLException("Missing dashboard totals");
            return new DashboardStats(result.getLong(1), result.getLong(2),
                    result.getLong(3), result.getLong(4));
        }
    }
}
