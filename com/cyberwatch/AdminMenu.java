package com.cyberwatch;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AdminMenu {

    Scanner scanner = new Scanner(System.in);

    public void showMenu() {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       CYBERWATCH ADMIN");
            System.out.println("================================");
            System.out.println("1. View Registered Users");
            System.out.println("2. View Login Logs");
            System.out.println("3. View Security Incidents");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                continue;
            }

            switch (choice) {
                case 1:
                    viewUsers();
                    break;

                case 2:
                    viewLoginLogs();
                    break;

                case 3:
                    viewIncidents();
                    break;

                case 4:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    public void viewUsers() throws RuntimeException {

        String query = "SELECT user_id, full_name, username, "
                + "email, role, account_status FROM users";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(query)) {

            System.out.println("\n--- REGISTERED USERS ---");

            while (result.next()) {
                System.out.println(
                        result.getInt("user_id") + " | "
                        + result.getString("full_name") + " | "
                        + result.getString("username") + " | "
                        + result.getString("email") + " | "
                        + result.getString("role") + " | "
                        + result.getString("account_status")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewLoginLogs() {

        String query = "SELECT * FROM login_logs ORDER BY attempt_time DESC";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(query)) {

            System.out.println("\n--- LOGIN HISTORY ---");

            while (result.next()) {
                System.out.println(
                        result.getString("entered_username") + " | "
                        + result.getString("login_status") + " | "
                        + result.getString("failure_reason") + " | "
                        + result.getString("source_ip") + " | "
                        + result.getTimestamp("attempt_time")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewIncidents() {

        String query = "SELECT * FROM security_incidents "
                + "ORDER BY created_at DESC";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(query)) {

            System.out.println("\n--- SECURITY INCIDENTS ---");

            while (result.next()) {
                System.out.println(
                        "ID: " + result.getInt("incident_id")
                        + " | Type: " + result.getString("incident_type")
                        + " | Severity: " + result.getString("severity")
                        + " | Status: " + result.getString("status")
                        + " | Time: " + result.getTimestamp("created_at")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}