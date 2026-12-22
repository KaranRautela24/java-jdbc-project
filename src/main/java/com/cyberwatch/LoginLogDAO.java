package com.cyberwatch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class LoginLogDAO {

    public void recordAttempt(
            Integer userId,
            String username,
            String status,
            String reason,
            String sourceIP) throws SQLException {

        String query = "INSERT INTO login_logs "
                + "(user_id, entered_username, login_status, "
                + "failure_reason, source_ip) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            if (userId == null) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, userId);
            }

            statement.setString(2, username);
            statement.setString(3, status);
            statement.setString(4, reason);
            statement.setString(5, sourceIP);

            statement.executeUpdate();
        }
    }
}