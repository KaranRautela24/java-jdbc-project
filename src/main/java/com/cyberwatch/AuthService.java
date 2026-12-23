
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

    private String deviceToken;
    public String deviceToken() { return deviceToken; }

    // The desktop client can only observe its own network interface.
    public User login(String username, String password) {

        String ip;
        try {
            ip = java.net.InetAddress.getLocalHost().getHostAddress().split("%")[0];
        } catch (java.net.UnknownHostException e) {
            ip = "unknown";
        }
        return login(username, password, ip, "Desktop · " + System.getProperty("os.name"));
    }

    public User login(String username, String password, String sourceIP, String device) {
        deviceToken = null;
        device = java.util.Objects.toString(device, "Browser");
        device = device.substring(0, Math.min(250, device.length()));
        lastMessage = "";

        try {

            Ops.install();
            if (username == null || password == null || username.length()>50) {
                lastMessage = "Invalid credentials.";
                return null;
            }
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

                lastMessage = "Invalid credentials.";
                return null;
            }

            int id = user.getUserId();
            if (Ops.exists("SELECT 1 FROM decoys WHERE user_id=?", id)) {
                loginLogDAO.recordAttempt(id,username,"FAILED","DECOY_ACCESS",sourceIP);
                incidentService.createIncident(id,"DECOY_ACCESS","Attempt on monitored account #" + id,sourceIP,"HIGH");
                lastMessage = "Invalid credentials.";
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
                if (Risk.review(user, sourceIP, device)) {
                    loginLogDAO.recordAttempt(id,username,"FAILED","REVIEW_REQUIRED",sourceIP);
                    lastMessage = "Sign-in held for administrator review. Try again after review.";
                    return null;
                }
                deviceToken = java.util.UUID.randomUUID().toString();
                Ops.execute("INSERT INTO device_sessions(token,user_id,device,ip) VALUES(?,?,?,?)",
                        deviceToken,id,device,sourceIP);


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

                lastMessage = "Invalid credentials.";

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

            lastMessage = "Sign-in unavailable. Please try again.";
            e.printStackTrace();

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
