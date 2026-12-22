
package com.cyberwatch;

import javax.swing.*;
import java.awt.*;

public class Main {

    private static AuthService authService = new AuthService();

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Main().showLoginWindow();
        });
    }

    private void showLoginWindow() {

        JFrame frame = new JFrame("CyberWatch SOC");
        frame.setSize(450, 480);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 25, 38));
        panel.setLayout(null);

        JLabel title = new JLabel("CYBERWATCH");
        title.setBounds(110, 35, 250, 40);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 27));

        JLabel subtitle = new JLabel("SECURITY OPERATIONS CENTER");
        subtitle.setBounds(105, 75, 250, 20);
        subtitle.setForeground(new Color(120, 160, 190));

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(65, 120, 300, 25);
        usernameLabel.setForeground(Color.WHITE);

        JTextField usernameField = new JTextField();
        usernameField.setBounds(65, 150, 310, 38);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(65, 200, 300, 25);
        passwordLabel.setForeground(Color.WHITE);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(65, 230, 310, 38);

        // Error and countdown message
        JLabel errorLabel = new JLabel("");
        errorLabel.setBounds(65, 275, 320, 25);
        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(65, 315, 145, 40);
        loginButton.setBackground(new Color(30, 130, 200));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        JButton registerButton = new JButton("REGISTER");
        registerButton.setBounds(230, 315, 145, 40);
        registerButton.setBackground(new Color(45, 55, 70));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);

        JLabel footer = new JLabel("CyberWatch | Mini SOC Simulator");
        footer.setBounds(105, 390, 250, 25);
        footer.setForeground(Color.GRAY);

        // Timer reference so an old countdown can be stopped
        final Timer[] countdownTimer = {null};

        loginButton.addActionListener(e -> {

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {

                errorLabel.setForeground(Color.RED);
                errorLabel.setText("Enter username and password.");
                return;
            }

            // Stop previous countdown
            if (countdownTimer[0] != null) {
                countdownTimer[0].stop();
            }

            User user = authService.login(username, password);

            if (user != null) {

                errorLabel.setForeground(Color.GREEN);
                errorLabel.setText("Login successful!");

                passwordField.setText("");

                JOptionPane.showMessageDialog(
                        frame,
                        "Welcome, " + user.getFullName()
                );

                if (user.getRole().equals("ADMIN")) {

                    JOptionPane.showMessageDialog(
                            frame,
                            "Admin login successful!"
                    );

                    new AdminMenu().showMenu();

                } else {

                    JOptionPane.showMessageDialog(
                            frame,
                            "User login successful!"
                    );
                }

            } else {

                errorLabel.setForeground(Color.RED);
                errorLabel.setText(authService.getLastMessage());

                passwordField.setText("");

                try {

                    long remaining =
                            authService.getBlockRemainingSeconds(username);

                    if (remaining > 0) {

                        final long[] timeLeft = {remaining};

                        countdownTimer[0] = new Timer(1000, event -> {

                            long minutes = timeLeft[0] / 60;
                            long seconds = timeLeft[0] % 60;

                            errorLabel.setText(
                                    String.format(
                                            "Blocked: %02dm %02ds remaining",
                                            minutes, seconds
                                    )
                            );

                            timeLeft[0]--;

                            if (timeLeft[0] < 0) {

                                ((Timer) event.getSource()).stop();

                                errorLabel.setForeground(Color.GREEN);
                                errorLabel.setText(
                                        "You can try logging in again."
                                );
                            }
                        });

                        countdownTimer[0].setInitialDelay(0);
                        countdownTimer[0].start();
                    }

                } catch (Exception ex) {

                    errorLabel.setText(
                            "Unable to check account status."
                    );

                    System.out.println(ex.getMessage());
                }
            }
        });

        registerButton.addActionListener(e -> {

            if (countdownTimer[0] != null) {
                countdownTimer[0].stop();
            }

            frame.dispose();
            showRegisterWindow();
        });

        panel.add(title);
        panel.add(subtitle);
        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(errorLabel);
        panel.add(loginButton);
        panel.add(registerButton);
        panel.add(footer);

        frame.add(panel);
        frame.setVisible(true);
    }

    private void showRegisterWindow() {

        JFrame frame = new JFrame("CyberWatch Registration");
        frame.setSize(450, 520);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 25, 38));
        panel.setLayout(null);

        JLabel title = new JLabel("CREATE ACCOUNT");
        title.setBounds(105, 30, 280, 40);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel nameLabel = new JLabel("Full Name");
        nameLabel.setBounds(65, 95, 300, 25);
        nameLabel.setForeground(Color.WHITE);

        JTextField nameField = new JTextField();
        nameField.setBounds(65, 120, 310, 35);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(65, 165, 300, 25);
        usernameLabel.setForeground(Color.WHITE);

        JTextField usernameField = new JTextField();
        usernameField.setBounds(65, 190, 310, 35);

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setBounds(65, 235, 300, 25);
        emailLabel.setForeground(Color.WHITE);

        JTextField emailField = new JTextField();
        emailField.setBounds(65, 260, 310, 35);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(65, 305, 300, 25);
        passwordLabel.setForeground(Color.WHITE);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(65, 330, 310, 35);

        JLabel registerMessage = new JLabel("");
        registerMessage.setBounds(65, 370, 310, 20);
        registerMessage.setForeground(Color.RED);

        JButton registerButton = new JButton("CREATE ACCOUNT");
        registerButton.setBounds(65, 400, 180, 40);
        registerButton.setBackground(new Color(30, 130, 200));
        registerButton.setForeground(Color.WHITE);

        JButton backButton = new JButton("BACK");
        backButton.setBounds(255, 400, 120, 40);
        backButton.setBackground(new Color(45, 55, 70));
        backButton.setForeground(Color.WHITE);

        registerButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (name.isEmpty() || username.isEmpty()
                    || email.isEmpty() || password.isEmpty()) {

                registerMessage.setForeground(Color.RED);
                registerMessage.setText("Please fill all fields.");
                return;
            }

            authService.register(name, username, email, password);

            String message = authService.getLastMessage();

            if (message.equals("Registration successful!")) {
                registerMessage.setForeground(Color.GREEN);
            } else {
                registerMessage.setForeground(Color.RED);
            }

            registerMessage.setText(message);
            passwordField.setText("");
        });

        backButton.addActionListener(e -> {
            frame.dispose();
            showLoginWindow();
        });

        panel.add(title);
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(registerMessage);
        panel.add(registerButton);
        panel.add(backButton);

        frame.add(panel);
        frame.setVisible(true);
    }
}
