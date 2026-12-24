package com.cyberwatch;

import java.sql.SQLException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

public class PoolTest {
    @Test
    public void reusesConnectionAndResetsTransactionState() throws SQLException {
        assumeTrue(Boolean.getBoolean("cyberwatch.testMysql"));
        long id;
        try (var connection = DBConnection.getConnection();
             var statement = connection.createStatement();
             var result = statement.executeQuery("SELECT CONNECTION_ID()")) {
            assertTrue(result.next());
            id = result.getLong(1);
            connection.setAutoCommit(false);
        }
        try (var connection = DBConnection.getConnection();
             var statement = connection.createStatement();
             var result = statement.executeQuery("SELECT CONNECTION_ID()")) {
            assertTrue(connection.getAutoCommit());
            assertTrue(result.next());
            assertEquals(id, result.getLong(1));
        }
    }
}
