
package com.cyberwatch;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.*;

public class Main {

    private static final AuthService authService = new AuthService();

    // ---------------- DESIGN SYSTEM ----------------

    private static final Color BACKGROUND = new Color(0xf5f7fa);
    private static final Color SURFACE = new Color(0xffffff);
    private static final Color FIELD_COLOR = new Color(0xffffff);

    private static final Color ACCENT = new Color(0x087569);

    private static final Color TEXT = new Color(0x172739);
    private static final Color MUTED = new Color(0x596b7e);
    private static final Color BORDER = new Color(0xcbd5df);

    private static final Color ERROR = new Color(0xad3735);

    private static final Font FONT =
            new Font("Noto Sans", Font.PLAIN, 13);

    private static final Font BOLD_FONT =
            new Font("Noto Sans", Font.BOLD, 13);

    // ---------------- MAIN ----------------

    public static void main(String[] args) {

        Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::shutdown));
        SwingUtilities.invokeLater(() -> {
            applyTheme();
            new Main().showLoginWindow();
        });
    }

    static void applyTheme() {
        com.formdev.flatlaf.FlatLightLaf.setup();
        UIManager.put("defaultFont", FONT);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.arc", 12);
        UIManager.put("Button.margin", new Insets(7, 15, 7, 15));
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("TabbedPane.underlineColor", ACCENT);
        UIManager.put("TabbedPane.selectedBackground", SURFACE);
        UIManager.put("TabbedPane.tabHeight", 44);
        UIManager.put("TableHeader.height", 40);
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.selectionBackground", new Color(0xdef5ed));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.alternateRowColor", new Color(0xf7fafb));
    }

    // ---------------- COMMON UI METHODS ----------------

    private JFrame createFrame(String title, int width, int height) {

        JFrame frame = new JFrame(title);

        frame.setSize(width, height);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setIconImage(createAppIcon());

        // Explicit application shutdown
        frame.addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });

        return frame;
    }

    private JPanel createBackground() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND);

        return panel;
    }

    private RoundedPanel createCard() {

        RoundedPanel card = new RoundedPanel(SURFACE, 8);

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(
                new EmptyBorder(30, 36, 30, 36)
        );

        return card;
    }

    private JLabel createLabel(String value) {

        JLabel label = new JLabel(value);
        label.setFont(BOLD_FONT);
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JLabel createMessageLabel() {

        JLabel label = new JLabel(" ");
        label.setFont(FONT);
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JTextField createTextField() {

        JTextField field = new JTextField();

        field.setFont(FONT);
        field.setForeground(TEXT);
        field.setBackground(FIELD_COLOR);
        field.setCaretColor(ACCENT);

        field.setBorder(
                new CompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(9, 12, 9, 12)
                )
        );

        field.setPreferredSize(new Dimension(330, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        return field;
    }

    private JPasswordField createPasswordField() {

        JPasswordField field = new JPasswordField();

        field.setFont(FONT);
        field.setForeground(TEXT);
        field.setBackground(FIELD_COLOR);
        field.setCaretColor(ACCENT);

        field.setBorder(
                new CompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(9, 12, 9, 12)
                )
        );

        field.setPreferredSize(new Dimension(330, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        return field;
    }

    private JButton createButton(String text, boolean primary) {

        JButton button = new JButton(text);

        button.setFont(BOLD_FONT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setPreferredSize(new Dimension(150, 42));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        if (primary) {

            button.setBackground(ACCENT);
            button.setForeground(new Color(0xffffff));

            button.setBorder(
                    new LineBorder(ACCENT, 1, true)
            );

        } else {

            button.setBackground(SURFACE);
            button.setForeground(TEXT);

            button.setBorder(
                    new LineBorder(BORDER, 1, true)
            );
        }

        button.setOpaque(true);

        return button;
    }

    private void addField(
            JPanel panel,
            String labelText,
            JComponent field
    ) {

        panel.add(createLabel(labelText));
        panel.add(Box.createVerticalStrut(7));
        panel.add(field);
        panel.add(Box.createVerticalStrut(19));
    }

    private JPanel createBrandHeader() {

        JPanel header = new JPanel();

        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel brand = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        brand.setOpaque(false);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logo = new JLabel(new ShieldIcon(30));

        JLabel title = new JLabel("CyberWatch");
        title.setFont(new Font("Noto Sans", Font.BOLD, 24));
        title.setForeground(TEXT);

        brand.add(logo);
        brand.add(title);

        JLabel subtitle = new JLabel(
                "SECURITY OPERATIONS CENTER"
        );

        subtitle.setFont(new Font("Noto Sans", Font.PLAIN, 10));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(brand);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(27));

        return header;
    }

    private void showMessage(
            JLabel label,
            String message,
            boolean success
    ) {

        label.setForeground(success ? ACCENT : ERROR);
        label.setText(message);
    }

    // ---------------- LOGIN WINDOW ----------------

    private void showLoginWindow() {

        JFrame frame = createFrame(
                "CyberWatch | Secure Login", 500, 590
        );

        JPanel background = createBackground();
        RoundedPanel card = createCard();

        JTextField usernameField = createTextField();
        JPasswordField passwordField = createPasswordField();

        JLabel errorLabel = createMessageLabel();

        JButton loginButton = createButton("Sign in", true);

        JButton registerButton = createButton(
                "Create account", false
        );

        card.add(createBrandHeader());

        JLabel heading = new JLabel("Sign in");
        heading.setFont(new Font("Noto Sans", Font.BOLD, 19));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                "Access your security workspace."
        );

        description.setFont(FONT);
        description.setForeground(MUTED);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(6));
        card.add(description);
        card.add(Box.createVerticalStrut(26));

        addField(card, "Username", usernameField);
        addField(card, "Password", passwordField);

        errorLabel.setPreferredSize(new Dimension(330, 30));
        errorLabel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 30)
        );

        card.add(errorLabel);
        card.add(Box.createVerticalStrut(5));

        JPanel buttons = new JPanel(
                new GridLayout(1, 2, 10, 0)
        );

        buttons.setOpaque(false);
        buttons.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 44)
        );

        buttons.add(loginButton);
        buttons.add(registerButton);

        card.add(buttons);
        card.add(Box.createVerticalStrut(25));

        JLabel footer = new JLabel(
                "CyberWatch"
        );

        footer.setFont(new Font("Noto Sans", Font.PLAIN, 10));
        footer.setForeground(MUTED);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(footer);

        background.add(card);
        frame.setContentPane(background);

        final Timer[] countdownTimer = {null};

        loginButton.addActionListener(e -> {

            String username = usernameField.getText().trim();

            String password = new String(
                    passwordField.getPassword()
            );

            if (username.isEmpty() || password.isEmpty()) {

                showMessage(
                        errorLabel,
                        "Enter your username and password.",
                        false
                );

                return;
            }

            if (countdownTimer[0] != null) {
                countdownTimer[0].stop();
            }

            loginButton.setEnabled(false);
            loginButton.setText("Signing in...");

            registerButton.setEnabled(false);
            usernameField.setEnabled(false);
            passwordField.setEnabled(false);
            runAsync(() -> {
                User user = authService.login(username, password);
                long remaining = user == null ? authService.getBlockRemainingSeconds(username) : 0;
                return new LoginResult(user, remaining);
            }, result -> {
                loginButton.setEnabled(true);
                loginButton.setText("Sign in");
                registerButton.setEnabled(true);
                usernameField.setEnabled(true);
                passwordField.setEnabled(true);
                passwordField.setText("");
                if (result == null) {
                    showMessage(errorLabel, "Unable to check account status.", false);
                } else if (result.user() != null) {
                    frame.dispose();
                    showSessionWindow(result.user());
                } else if (result.remaining() > 0) {
                    countdownTimer[0] = blockCountdown(errorLabel, result.remaining());
                    countdownTimer[0].start();
                } else {
                    showMessage(errorLabel, authService.getLastMessage(), false);
                }
            });
        });

        registerButton.addActionListener(e -> {

            if (countdownTimer[0] != null) {
                countdownTimer[0].stop();
            }

            frame.dispose();
            showRegisterWindow();
        });

        frame.setVisible(true);
    }

    private record LoginResult(User user, long remaining) {}

    static <T> void runAsync(java.util.concurrent.Callable<T> task, java.util.function.Consumer<T> complete) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override protected void done() {
                T result = null;
                try {
                    result = get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException e) {
                    System.getLogger(Main.class.getName()).log(System.Logger.Level.ERROR,
                            "Account operation failed", e.getCause());
                }
                complete.accept(result);
            }
        }.execute();
    }

    private Timer blockCountdown(JLabel label, long seconds) {
        long deadline = System.currentTimeMillis() + seconds * 1000;
        Timer timer = new Timer(1000, event -> {
            long left = (deadline - System.currentTimeMillis() + 999) / 1000;
            if (left <= 0) {
                ((Timer) event.getSource()).stop();
                showMessage(label, "Block expired. You can try again.", true);
            } else {
                showMessage(label, String.format("Account blocked: %02d:%02d remaining",
                        left / 60, left % 60), false);
            }
        });
        timer.setInitialDelay(0);
        return timer;
    }

    private void showSessionWindow(User user) {
        boolean admin = "ADMIN".equals(user.getRole());
        JFrame frame = createFrame("CyberWatch", admin ? 1080 : 860, admin ? 730 : 440);
        frame.setResizable(true);
        String token = authService.deviceToken();
        JPanel bar = new JPanel(new BorderLayout(20, 0));
        bar.setBorder(new EmptyBorder(12, 22, 12, 22));
        bar.setBackground(new Color(0x132538));
        JLabel brand = new JLabel("CyberWatch", new ShieldIcon(28), SwingConstants.LEFT);
        brand.setIconTextGap(10);
        brand.setForeground(Color.WHITE);
        brand.setFont(BOLD_FONT.deriveFont(19f));
        bar.add(brand, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        JLabel identity = createLabel(user.getUsername());
        identity.putClientProperty("html.disable", Boolean.TRUE);
        identity.setForeground(Color.WHITE);
        actions.add(identity);
        bar.add(actions, BorderLayout.EAST);
        if (admin) {
            JButton accounts = createButton("Manage accounts", false);
            accounts.addActionListener(event -> new AccountDialog(frame, user.getUserId(), token).setVisible(true));
            actions.add(accounts);
        }
        JButton logout = createButton("Log out", false);
        actions.add(logout);
        OperationsPanel panel = new OperationsPanel(user, token, logout::doClick);
        Runnable close = () -> {
            panel.stop();
            frame.dispose();
            new Thread(() -> {
                try { Ops.logout(token); }
                catch (java.sql.SQLException ex) { ex.printStackTrace(); }
            }).start();
        };
        logout.addActionListener(event -> {
            close.run();
            showLoginWindow();
        });
        for (WindowListener listener : frame.getWindowListeners()) frame.removeWindowListener(listener);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) { close.run(); }
        });
        frame.add(bar, BorderLayout.NORTH);
        frame.add(panel);
        frame.setVisible(true);
    }

    // ---------------- REGISTRATION WINDOW ----------------

    private void showRegisterWindow() {

        JFrame frame = createFrame(
                "CyberWatch | Create Account", 500, 680
        );

        JPanel background = createBackground();
        RoundedPanel card = createCard();

        JTextField nameField = createTextField();
        JTextField usernameField = createTextField();
        JTextField emailField = createTextField();
        JPasswordField passwordField = createPasswordField();

        JLabel registerMessage = createMessageLabel();

        JButton registerButton = createButton(
                "Create account", true
        );

        JButton backButton = createButton(
                "Back to login", false
        );

        card.add(createBrandHeader());

        JLabel heading = new JLabel("Create your account");
        heading.setFont(new Font("Noto Sans", Font.BOLD, 19));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                "Register to access CyberWatch."
        );

        description.setFont(FONT);
        description.setForeground(MUTED);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(6));
        card.add(description);
        card.add(Box.createVerticalStrut(24));

        addField(card, "Full name", nameField);
        addField(card, "Username", usernameField);
        addField(card, "Email address", emailField);
        addField(card, "Password", passwordField);

        registerMessage.setPreferredSize(
                new Dimension(330, 30)
        );

        registerMessage.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 30)
        );

        card.add(registerMessage);
        card.add(Box.createVerticalStrut(5));

        JPanel buttons = new JPanel(
                new GridLayout(1, 2, 10, 0)
        );

        buttons.setOpaque(false);
        buttons.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 44)
        );

        buttons.add(registerButton);
        buttons.add(backButton);

        card.add(buttons);

        background.add(card);
        frame.setContentPane(background);

        registerButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();

            String password = new String(
                    passwordField.getPassword()
            );

            if (name.isEmpty() || username.isEmpty()
                    || email.isEmpty() || password.isEmpty()) {

                showMessage(
                        registerMessage,
                        "Please complete all fields.",
                        false
                );

                return;
            }

            registerButton.setEnabled(false);
            registerButton.setText("Creating account...");

            backButton.setEnabled(false);
            for (JTextField field : new JTextField[]{nameField, usernameField, emailField, passwordField}) {
                field.setEnabled(false);
            }
            runAsync(() -> {
                authService.register(name, username, email, password);
                return authService.getLastMessage();
            }, message -> {
                showMessage(registerMessage, message == null ? "Unable to register." : message,
                        "Registration successful!".equals(message));
                passwordField.setText("");
                for (JTextField field : new JTextField[]{nameField, usernameField, emailField, passwordField}) {
                    field.setEnabled(true);
                }
                backButton.setEnabled(true);
                registerButton.setEnabled(true);
                registerButton.setText("Create account");
            });
        });

        backButton.addActionListener(e -> {

            frame.dispose();
            showLoginWindow();
        });

        frame.setVisible(true);
    }

    // ---------------- APPLICATION ICON ----------------

    private Image createAppIcon() {

        BufferedImage image = new BufferedImage(
                64, 64, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = image.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(new Color(0x132538));
        g.fillRoundRect(0, 0, 64, 64, 14, 14);

        new ShieldIcon(42).paintIcon(null, g, 11, 10);

        g.dispose();

        return image;
    }

    // ---------------- CUSTOM SHIELD ICON ----------------

    private static class ShieldIcon implements Icon {

        private final int size;

        ShieldIcon(int size) {
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(
                Component component,
                Graphics graphics,
                int x,
                int y
        ) {

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int[] px = {
                    x + size / 2,
                    x + size - 3,
                    x + size - 5,
                    x + size - 9,
                    x + size / 2,
                    x + 9,
                    x + 5,
                    x + 3
            };

            int[] py = {
                    y + 2,
                    y + size / 5,
                    y + size / 2,
                    y + size * 3 / 4,
                    y + size - 2,
                    y + size * 3 / 4,
                    y + size / 2,
                    y + size / 5
            };

            Polygon shield = new Polygon(px, py, px.length);

            g.setColor(component == null || component.getForeground().equals(Color.WHITE) ? new Color(0x5bd2bc) : ACCENT);
            g.setStroke(new BasicStroke(2.2f));
            g.drawPolygon(shield);

            g.drawLine(
                    x + size / 3,
                    y + size / 2,
                    x + size / 2 - 1,
                    y + size * 2 / 3
            );

            g.drawLine(
                    x + size / 2 - 1,
                    y + size * 2 / 3,
                    x + size * 3 / 4,
                    y + size / 3
            );

            g.dispose();
        }
    }

    // ---------------- ROUNDED PANEL ----------------

    private static class RoundedPanel extends JPanel {

        private final Color backgroundColor;
        private final int radius;

        RoundedPanel(Color backgroundColor, int radius) {

            this.backgroundColor = backgroundColor;
            this.radius = radius;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g.setColor(backgroundColor);

            g.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    radius, radius
            );

            g.dispose();

            super.paintComponent(graphics);
        }
    }
}
