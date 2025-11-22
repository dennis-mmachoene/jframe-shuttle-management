// src/main/java/com/shuttle/ui/LoginFrame.java
package com.shuttle.ui;

import com.shuttle.entity.User;
import com.shuttle.service.AuthenticationService;

import javax.swing.*;
import java.awt.*;

/**
 * Login screen for user authentication
 */
public class LoginFrame extends JFrame {
    private final AuthenticationService authService;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;

    public LoginFrame() {
        this.authService = new AuthenticationService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Shuttle Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Title
        JLabel titleLabel = new JLabel("Shuttle Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Login form
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        usernameField = new JTextField(20);
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        // Login button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(100, 30));
        loginButton.addActionListener(e -> handleLogin());
        formPanel.add(loginButton, gbc);

        // Status label
        gbc.gridy = 3;
        gbc.insets = new Insets(5, 5, 5, 5);
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(Color.RED);
        formPanel.add(statusLabel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Info panel
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        JLabel infoLabel = new JLabel("Default credentials:", SwingConstants.CENTER);
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel adminLabel = new JLabel("Username: admin, Password: admin123", SwingConstants.CENTER);
        adminLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        infoPanel.add(infoLabel);
        infoPanel.add(adminLabel);
        mainPanel.add(infoPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Enter key listener
        passwordField.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        System.out.println("=== handleLogin() called ===");

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        System.out.println("Username entered: '" + username + "'");
        System.out.println("Password length: " + password.length());

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Validation failed: username or password is empty");
            statusLabel.setText("Please enter username and password");
            return;
        }

        System.out.println("Attempting login for user: " + username);
        boolean loginSuccess = authService.login(username, password);
        System.out.println("Login attempt result: " + loginSuccess);

        if (loginSuccess) {
            User user = authService.getCurrentUser();
            System.out.println("Current user retrieved: " + (user != null ? user.toString() : "null"));

            statusLabel.setForeground(Color.GREEN);
            statusLabel.setText("Login successful!");

            // Open main application
            SwingUtilities.invokeLater(() -> {
                System.out.println("Opening MainFrame...");
                MainFrame mainFrame = new MainFrame(authService);
                mainFrame.setVisible(true);
                System.out.println("MainFrame opened, disposing LoginFrame");
                dispose();
            });
        } else {
            System.out.println("Login failed: invalid credentials");
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Invalid username or password");
            passwordField.setText("");
        }

        System.out.println("=== handleLogin() completed ===\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginFrame().setVisible(true);
        });
    }
}