
package com.cyberwatch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class AdminDAO {

    public Map<String, Integer> getDashboardStats()
            throws SQLException {

        Map<String, Integer> stats = new HashMap<>();

        try (Connection connection = DBConnection.getConnection()) {

            stats.put("totalUsers",
                    getCount(connection,
                            "SELECT COUNT(*) FROM users"));

            stats.put("failedLogins",
                    getCount(connection,
                            "SELECT COUNT(*) FROM login_logs "
                            + "WHERE login_status = 'FAILED' "
                            + "AND attempt_time >= NOW() - INTERVAL 24 HOUR"));

            stats.put("openIncidents",
                    getCount(connection,
                            "SELECT COUNT(*) FROM security_incidents "
                            + "WHERE status IN ('OPEN', 'INVESTIGATING')"));

            stats.put("blockedAccounts",
                    getCount(connection,
                            "SELECT COUNT(*) FROM users "
                            + "WHERE account_status = 'BLOCKED'"));
        }

        return stats;
    }

    private int getCount(Connection connection, String query)
            throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(query);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }
        }

        return 0;
    }
}
