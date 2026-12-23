package com.cyberwatch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ThreatDetectionService {

    public boolean checkBruteForce(int userId) throws SQLException {

        String query = "SELECT login_status FROM login_logs "
                + "WHERE user_id = ? "
                + "AND attempt_time >= NOW() - INTERVAL 10 MINUTE "
                + "ORDER BY attempt_time DESC, log_id DESC "
                + "LIMIT 5";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                int failedAttempts = 0;
                int totalAttempts = 0;

                while (result.next()) {

                    totalAttempts++;

                    if (result.getString("login_status").equals("FAILED")) {
                        failedAttempts++;
                    } else {
                        break;
                    }
                }

                return totalAttempts == 5 && failedAttempts == 5;
            }
        }
    }
}