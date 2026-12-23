
package com.cyberwatch;

import java.sql.*;

public class UserDAO {

    // Get remaining account block time in seconds
    public long getBlockRemainingSeconds(String username)
            throws SQLException {

        String query =
                "SELECT TIMESTAMPDIFF(SECOND, NOW(), MAX(b.expires_at)) "
                + "AS remaining "
                + "FROM blocked_accounts b "
                + "JOIN users u ON b.user_id = u.user_id "
                + "WHERE u.username = ? "
                + "AND b.expires_at > NOW()";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getLong("remaining");
                }
            }
        }

        return 0;
    }

    // Find user using username
    public User findByUsername(String username)
            throws SQLException {

        String query =
                "SELECT * FROM users WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new User(
                            result.getInt("user_id"),
                            result.getString("full_name"),
                            result.getString("username"),
                            result.getString("email"),
                            result.getString("password_hash"),
                            result.getString("role"),
                            result.getString("account_status")
                    );
                }
            }
        }

        return null;
    }

    // Register a new user
    public void registerUser(User user) throws SQLException {

        String query =
                "INSERT INTO users "
                + "(full_name, username, email, password_hash) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getPasswordHash());

            statement.executeUpdate();

            System.out.println("User registered successfully!");
        }
    }

    // Block account for 15 minutes
    public void blockAccount(int userId) throws SQLException {

        String updateQuery =
                "UPDATE users SET account_status = 'BLOCKED' "
                + "WHERE user_id = ?";

        String insertQuery =
                "INSERT INTO blocked_accounts "
                + "(user_id, reason, expires_at, is_manual) "
                + "VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 15 MINUTE), FALSE)";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // Update account status
                try (PreparedStatement update =
                             connection.prepareStatement(updateQuery)) {

                    update.setInt(1, userId);
                    update.executeUpdate();
                }

                // Record block details
                try (PreparedStatement insert =
                             connection.prepareStatement(insertQuery)) {

                    insert.setInt(1, userId);
                    insert.setString(
                            2, "Brute-force login detected"
                    );

                    insert.executeUpdate();
                }

                try (var revoke = Ops.bind(connection, "UPDATE device_sessions SET revoked=1 WHERE user_id=?", userId)) {
                    revoke.executeUpdate();
                }
                connection.commit();

                System.out.println(
                        "Account blocked for 15 minutes!"
                );

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }
        }
    }

    // Historical blocks must never clear a newer or indefinite block.
    public void unblockExpiredAccount(String username) throws SQLException {
        String query = """
                UPDATE users u SET account_status = 'ACTIVE'
                WHERE u.account_status = 'BLOCKED'
                  AND (SELECT MAX(b.expires_at IS NULL OR b.expires_at > NOW())
                       FROM blocked_accounts b WHERE b.user_id = u.user_id) = 0
                """ + (username == null ? "" : " AND u.username = ?");
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            if (username != null) statement.setString(1, username);
            statement.executeUpdate();
        }
    }
}
