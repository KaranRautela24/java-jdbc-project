package com.cyberwatch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class IncidentService {
    public boolean incidentExists(int userId) throws SQLException {

    String query = "SELECT incident_id FROM security_incidents "
            + "WHERE user_id = ? "
            + "AND incident_type = 'BRUTE_FORCE_ATTEMPT' "
            + "AND status IN ('OPEN', 'INVESTIGATING') "
            + "AND created_at >= NOW() - INTERVAL 10 MINUTE "
            + "LIMIT 1";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(query)) {

        statement.setInt(1, userId);

        try (java.sql.ResultSet result = statement.executeQuery()) {
            return result.next();
        }
    }
}

    public void createIncident(
            int userId,
            String incidentType,
            String description,
            String sourceIP,
            String severity) throws SQLException {

        String query = "INSERT INTO security_incidents "
                + "(user_id, incident_type, description, source_ip, severity) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setInt(1, userId);
            statement.setString(2, incidentType);
            statement.setString(3, description);
            statement.setString(4, sourceIP);
            statement.setString(5, severity);

            statement.executeUpdate();

            System.out.println("Security incident created!");
        }
    }
}