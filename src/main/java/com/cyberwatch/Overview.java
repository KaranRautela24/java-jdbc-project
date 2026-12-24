package com.cyberwatch;

import java.sql.SQLException;
import java.util.List;

record Overview(List<List<String>> risks, List<List<String>> activity,
                List<List<String>> incidents, List<List<String>> sources, String generated,
                AdminDAO.DashboardStats stats) {
    static Overview load() throws SQLException {
        new UserDAO().unblockExpiredAccount(null);
        return new Overview(Risk.scores(null), Ops.rows("""
                SELECT DATE_FORMAT(attempt_time,'%Y-%m-%d'), HOUR(attempt_time),
                SUM(login_status='SUCCESS'),SUM(login_status='FAILED')
                FROM login_logs WHERE attempt_time>=CURDATE()-INTERVAL 6 DAY
                GROUP BY 1,2 ORDER BY 1,2
                """), Ops.rows("""
                SELECT i.incident_id, i.created_at, COALESCE(u.username,'Deleted account'),
                       i.incident_type, i.severity, i.status, i.source_ip, i.description
                FROM security_incidents i LEFT JOIN users u ON i.user_id=u.user_id
                ORDER BY i.incident_id DESC
                """), recentSources(), Ops.rows("SELECT NOW()").getFirst().getFirst(),
                new AdminDAO().getDashboardStats());
    }

    static List<List<String>> recentSources() throws SQLException {
        return Ops.rows("""
                SELECT source_ip, COUNT(*), SUM(login_status='FAILED') FROM login_logs
                WHERE attempt_time>=NOW()-INTERVAL 24 HOUR GROUP BY source_ip ORDER BY 2 DESC
                """);
    }

    static List<List<String>> alerts(long after) throws SQLException {
        return Ops.rows("""
                SELECT incident_id,incident_type,severity,source_ip FROM security_incidents
                WHERE incident_id>? ORDER BY incident_id DESC LIMIT 10
                """, after);
    }

    int total(int column) {
        return activity.stream().mapToInt(row -> Integer.parseInt(row.get(column))).sum();
    }

    String recommendation() {
        if (incidents.stream().anyMatch(i -> i.get(3).equals("SIGN_IN_REVIEW") && !i.get(5).equals("RESOLVED")))
            return "Verify pending sign-in requests before resolving them.";
        if (incidents.stream().anyMatch(i -> !i.get(5).equals("RESOLVED")))
            return "Review open incidents and record findings before closing them.";
        return "Check unfamiliar devices and review accounts with elevated risk.";
    }
}
