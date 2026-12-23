package com.cyberwatch;

import java.sql.SQLException;
import java.util.List;

final class Risk {
    // Shared rolling window for the dashboard and sign-in policy.
    private static final String SIGNALS = """
            SELECT u.user_id, u.username, COUNT(l.log_id) failures,
                   COUNT(DISTINCT l.source_ip) sources,
                   SUM(IF(l.attempt_time >= NOW()-INTERVAL 1 MINUTE,1,0)) burst,
                   IF(d.user_id IS NULL, u.account_status, 'DECOY') kind
            FROM users u LEFT JOIN login_logs l ON l.user_id=u.user_id
              AND l.login_status='FAILED' AND l.attempt_time>=NOW()-INTERVAL 24 HOUR
            LEFT JOIN decoys d ON u.user_id=d.user_id
            """;
    private static final String SCORE = """
            SELECT user_id, username, LEAST(100, failures*10 + IF(burst>=3,25,0)
            + IF(sources>=2,15,0) + IF(kind='BLOCKED',25,0)
            + IF(kind='DECOY' AND failures>0,100,0)) AS score, failures,sources,burst,kind
            FROM (
            """;

    static List<List<String>> scores(Integer user) throws SQLException {
        String sql = SCORE + SIGNALS + (user == null ? "" : " WHERE u.user_id=? ")
                + " GROUP BY u.user_id,u.username,d.user_id,u.account_status) signals ORDER BY score DESC,username";
        return user == null ? Ops.rows(sql) : Ops.rows(sql,user);
    }

    static boolean review(User user, String ip, String device) throws SQLException {
        int id = user.getUserId();
        // Keep administrative recovery available. The existing automatic lockout applies to all roles.
        if ("ADMIN".equals(user.getRole())) return false;
        // A pending decision outlives the short scoring windows that triggered it.
        if (Ops.exists("""
                SELECT 1 FROM security_incidents WHERE user_id=? AND source_ip=?
                AND incident_type='SIGN_IN_REVIEW' AND status IN ('OPEN','INVESTIGATING')
                LIMIT 1
                """, id, ip)) return true;
        int risk = Integer.parseInt(scores(id).getFirst().get(2));
        if (risk < 35 || Ops.exists("""
                SELECT 1 FROM device_sessions WHERE user_id=? AND ip=? AND device=?
                AND started>NOW()-INTERVAL 30 DAY LIMIT 1
                """,id,ip,device)) return false;
        boolean unusual = Ops.exists("""
                SELECT 1 FROM device_sessions WHERE user_id=? AND started>NOW()-INTERVAL 30 DAY
                HAVING COUNT(*)>=5 AND SUM(HOUR(started)=HOUR(NOW()))=0
                """,id);
        int signInRisk = Math.min(100, risk + 15 + (unusual ? 10 : 0));
        if (signInRisk < 60) return false;
        if (Ops.exists("""
                SELECT 1 FROM security_incidents i JOIN incident_notes n USING(incident_id)
                WHERE i.user_id=? AND i.incident_type='SIGN_IN_REVIEW' AND i.source_ip=?
                AND i.status='RESOLVED' AND n.state='RESOLVED' AND n.recorded>NOW()-INTERVAL 10 MINUTE
                """,id,ip)) return false;
        new IncidentService().createIncident(id, "SIGN_IN_REVIEW",
                "Unfamiliar device for user #" + id + " · score " + signInRisk
                + (unusual ? " (unusual hour)" : "")
                + ". Resolving allows a password retry from this IP for 10 minutes.", ip, "HIGH");
        return true;
    }
}
