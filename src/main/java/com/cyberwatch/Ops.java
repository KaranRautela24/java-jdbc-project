package com.cyberwatch;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

final class Ops {
    private static volatile boolean ready;

    static synchronized void install() throws SQLException {
        if (ready) return;
        try (var file = Ops.class.getResourceAsStream("/operations.sql");
             var c = DBConnection.getConnection(); var s = c.createStatement()) {
            for (String sql : new String(file.readAllBytes(), StandardCharsets.UTF_8).split(";")) {
                if (!sql.isBlank()) s.execute(sql);
            }
            ready = true;
        } catch (IOException e) {
            throw new SQLException(e);
        }
    }

    static PreparedStatement bind(Connection c, String sql, Object... args) throws SQLException {
        var p = c.prepareStatement(sql);
        for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
        return p;
    }

    static int execute(String sql, Object... args) throws SQLException {
        try (var c = DBConnection.getConnection(); var p = bind(c, sql, args)) {
            return p.executeUpdate();
        }
    }

    static List<List<String>> rows(String sql, Object... args) throws SQLException {
        try (var c = DBConnection.getConnection(); var p = bind(c, sql, args); var r = p.executeQuery()) {
            List<List<String>> rows = new ArrayList<>();
            int width = r.getMetaData().getColumnCount();
            while (r.next()) {
                List<String> row = new ArrayList<>();
                for (int i = 1; i <= width; i++) row.add(Objects.toString(r.getString(i), "—"));
                rows.add(row);
            }
            return rows;
        }
    }

    static boolean exists(String sql, Object... args) throws SQLException {
        return !rows(sql, args).isEmpty();
    }

    static boolean valid(int user, String token) throws SQLException {
        if (token == null) return false;
        return execute("""
            UPDATE device_sessions d JOIN users u ON u.user_id=d.user_id SET d.seen=NOW()
            WHERE d.token=? AND d.user_id=? AND d.revoked=0 AND u.account_status='ACTIVE'
            AND d.seen > NOW() - INTERVAL 30 MINUTE
            """, token, user) == 1;
    }

    static void logout(String token) throws SQLException {
        execute("UPDATE device_sessions SET revoked=1 WHERE token=?", token);
    }

    static List<List<String>> devices(int user, String token) throws SQLException {
        return rows("""
                SELECT id, IF(token=?, 'This device', 'Remote'), device, ip, started, seen
                FROM device_sessions WHERE user_id=? AND revoked=0
                AND seen>NOW()-INTERVAL 30 MINUTE ORDER BY seen DESC
                """, token, user);
    }

    static void revoke(int user, long id) throws SQLException {
        execute("UPDATE device_sessions SET revoked=1 WHERE user_id=? AND id=?", user, id);
    }

    static void decoy(String name) throws SQLException {
        if (name == null || !name.matches("[a-zA-Z0-9_.-]{3,50}"))
            throw new IllegalArgumentException("Use 3 to 50 letters, digits, dots, underscores or hyphens.");
        try (var c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (var p = bind(c, """
                    INSERT INTO users(full_name,username,email,password_hash,role)
                    VALUES('Monitored decoy',?,?,?,'USER')
                    """, name, UUID.randomUUID()+"@example.invalid", "disabled")) {
                p.executeUpdate();
                try (var s = c.createStatement()) {
                    s.executeUpdate("INSERT INTO decoys VALUES(LAST_INSERT_ID())");
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    static void note(int admin, int incident, String state, String text) throws SQLException {
        if (!List.of("OPEN","INVESTIGATING","RESOLVED").contains(state)
                || text == null || text.isBlank() || text.length()>2000)
            throw new IllegalArgumentException("Choose a status and enter 1–2000 characters.");
        try (var c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (var p = bind(c,"UPDATE security_incidents SET status=? WHERE incident_id=?",state,incident);
                 var q = bind(c,"INSERT INTO incident_notes(incident_id,author,state,note) VALUES(?,?,?,?)",
                         incident,admin,state,text)) {
                p.executeUpdate();
                q.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    static List<List<String>> timeline(int incident) throws SQLException {
        return rows("""
            SELECT happened, event, details FROM (
              SELECT created_at happened, incident_type event, description details, 2 seq, incident_id id
              FROM security_incidents WHERE incident_id=?
              UNION ALL SELECT l.attempt_time, l.login_status, CONCAT_WS(' ',l.source_ip,l.failure_reason),1,l.log_id
              FROM login_logs l JOIN security_incidents i ON i.user_id=l.user_id
              WHERE i.incident_id=? AND l.attempt_time BETWEEN i.created_at-INTERVAL 30 MINUTE AND i.created_at+INTERVAL 30 MINUTE
              UNION ALL SELECT b.blocked_at,'BLOCK',b.reason,3,b.block_id
              FROM blocked_accounts b JOIN security_incidents i ON b.user_id=i.user_id
              WHERE i.incident_id=? AND b.blocked_at BETWEEN i.created_at-INTERVAL 30 MINUTE AND i.created_at+INTERVAL 30 MINUTE
              UNION ALL SELECT recorded,state,CONCAT('Admin #',author,' · ',note),4,id
              FROM incident_notes WHERE incident_id=?
            ) events ORDER BY happened,seq,id
            """,incident,incident,incident,incident);
    }
}
