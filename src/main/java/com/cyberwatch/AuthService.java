
package com.cyberwatch;

import java.sql.SQLException;

public class AuthService {

    private UserDAO userDAO = new UserDAO();
    private LoginLogDAO loginLogDAO = new LoginLogDAO();

    private ThreatDetectionService threatDetection =
            new ThreatDetectionService();

    private IncidentService incidentService =
            new IncidentService();

    private String lastMessage = "";

    // Get the latest message for the UI
    public String getLastMessage() {
        return lastMessage;
    }

    // Get remaining account block time
    public long getBlockRemainingSeconds(String username)
            throws SQLException {

        return userDAO.getBlockRemainingSeconds(username);
    }

    // Login method
    public User login(String username, String password) {

        String sourceIP = "192.168.1.10";
        lastMessage = "";

        try {

            // Remove expired temporary blocks
            userDAO.unblockExpiredAccount(username);

            // Find user
            User user = userDAO.findByUsername(username);

            // Check if username exists
            if (user == null) {

                loginLogDAO.recordAttempt(
                        null, username, "FAILED",
                        "USER_NOT_FOUND", sourceIP
                );

                lastMessage = "Username not found.";
                return null;
            }

            // Check if account is blocked
            if (user.getAccountStatus().equals("BLOCKED")) {

                loginLogDAO.recordAttempt(
                        user.getUserId(), username, "FAILED",
                        "ACCOUNT_BLOCKED", sourceIP
                );

                lastMessage =
                        "Your account is temporarily blocked.";

                return null;
            }

            // Verify password
            boolean valid = PasswordUtil.verifyPassword(
                    password,
                    user.getPasswordHash()
            );

            if (valid) {

                loginLogDAO.recordAttempt(
                        user.getUserId(), username, "SUCCESS",
                        null, sourceIP
                );

                lastMessage = "Login successful!";
                return user;

            } else {

                // Record failed login
                loginLogDAO.recordAttempt(
                        user.getUserId(), username, "FAILED",
                        "WRONG_PASSWORD", sourceIP
                );

                lastMessage = "Incorrect password.";

                // Check brute-force activity
                boolean suspicious =
                        threatDetection.checkBruteForce(
                                user.getUserId()
                        );

                if (suspicious) {

                    // Create incident if one does not already exist
                    if (!incidentService.incidentExists(
                            user.getUserId())) {

                        incidentService.createIncident(
                                user.getUserId(),
                                "BRUTE_FORCE_ATTEMPT",
                                "Five consecutive failed login attempts within 10 minutes.",
                                sourceIP,
                                "HIGH"
                        );
                    }

                    // Block account
                    userDAO.blockAccount(user.getUserId());

                    lastMessage =
                            "Too many failed attempts! Your account has been blocked.";
                }

                return null;
            }

        } catch (Exception e) {

            lastMessage = "Login error: " + e.getMessage();

            System.out.println(lastMessage);
            return null;
        }
    }

    // Registration method
    public void register(String fullName, String username,
                         String email, String password) {

        try {

            // Hash password
            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            // Create user
            User user = new User(
                    fullName,
                    username,
                    email,
                    hashedPassword
            );

            // Save user in database
            userDAO.registerUser(user);

            lastMessage = "Registration successful!";

        } catch (SQLException e) {

            lastMessage =
                    "Registration failed: " + e.getMessage();

            System.out.println(lastMessage);

        } catch (Exception e) {

            lastMessage = "Error while hashing password.";

            System.out.println(lastMessage);
        }
    }
}
