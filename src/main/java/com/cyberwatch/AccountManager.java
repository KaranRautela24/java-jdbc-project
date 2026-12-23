package com.cyberwatch;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountManager {
    public record Account(int id, String username, String name, String email,
                          String role, String status, String until) {}

    public static boolean active(int id, String role) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            return authorized(c, id, role, false);
        }
    }

    private static boolean authorized(Connection c, int id, String role, boolean lock)
            throws SQLException {
        String sql = "SELECT role, account_status FROM users WHERE user_id = ?"
                + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() && role.equals(r.getString(1)) && "ACTIVE".equals(r.getString(2));
            }
        }
    }

    public static List<Account> list(int admin) throws SQLException {
        if (!active(admin, "ADMIN")) throw new SecurityException();
        new UserDAO().unblockExpiredAccount(null);
        String sql = """
                SELECT user_id, username, full_name, email, role, account_status,
                       (SELECT MAX(expires_at) FROM blocked_accounts b
                        WHERE b.user_id = u.user_id AND expires_at > NOW()) AS until_time
                FROM users u ORDER BY username
                """;
        List<Account> accounts = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                accounts.add(new Account(r.getInt(1), r.getString(2), r.getString(3),
                        r.getString(4), r.getString(5), r.getString(6), r.getString(7)));
            }
        }
        return accounts;
    }

    public static void change(int admin, int target, String action, String value, String unit)
            throws SQLException {
        if (admin == target) throw new IllegalArgumentException("You cannot change your own account.");
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (!authorized(c, admin, "ADMIN", true)) throw new SecurityException();
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT username FROM users WHERE user_id = ? FOR UPDATE")) {
                    p.setInt(1, target);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new IllegalArgumentException("Account no longer exists.");
                        if ("delete".equals(action) && !r.getString(1).equals(value)) {
                            throw new IllegalArgumentException("The username does not match.");
                        }
                    }
                }
                if ("delete".equals(action)) {
                    update(c, "UPDATE login_logs SET user_id = NULL WHERE user_id = ?", target);
                    update(c, "UPDATE security_incidents SET user_id = NULL WHERE user_id = ?", target);
                    update(c, "DELETE FROM blocked_accounts WHERE user_id = ?", target);
                    update(c, "DELETE FROM users WHERE user_id = ?", target);
                } else if ("block".equals(action)) {
                    int multiplier = switch (unit == null ? "" : unit) {
                        case "minutes" -> 1;
                        case "hours" -> 60;
                        case "days" -> 1440;
                        default -> throw new IllegalArgumentException("Choose minutes, hours or days.");
                    };
                    long minutes = (long) Integer.parseInt(value) * multiplier;
                    if (minutes < 1 || minutes > Integer.MAX_VALUE)
                        throw new IllegalArgumentException("Enter a positive duration within range.");
                    update(c, "UPDATE users SET account_status = 'BLOCKED' WHERE user_id = ?", target);
                    update(c, "UPDATE device_sessions SET revoked=1 WHERE user_id=?", target);
                    // Replace the previous manual timer, preserving automatic protections.
                    update(c, """
                            UPDATE blocked_accounts SET expires_at = NOW()
                            WHERE user_id = ? AND is_manual = TRUE
                            AND (expires_at IS NULL OR expires_at > NOW())
                            """, target);
                    try (PreparedStatement p = c.prepareStatement("""
                            INSERT INTO blocked_accounts(user_id, reason, expires_at, is_manual)
                            VALUES (?, ?, DATE_ADD(NOW(), INTERVAL ? MINUTE), TRUE)
                            """)) {
                        p.setInt(1, target);
                        p.setString(2, "Manual block by admin #" + admin);
                        p.setLong(3, minutes);
                        p.executeUpdate();
                    }
                } else throw new IllegalArgumentException("Unknown action.");
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static void update(Connection c, String sql, int id) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
