package com.cyberwatch;

import java.sql.SQLException;
import java.util.List;

final class AdminMenu {
    static List<List<String>> loginHistory() throws SQLException {
        return Ops.rows("""
                SELECT log_id, user_id, entered_username, login_status, failure_reason, source_ip, attempt_time
                FROM login_logs ORDER BY attempt_time DESC, log_id DESC
                """);
    }
}
