// src/main/java/com/shuttle/ui/MainFrame.java
package com.shuttle.ui;

import com.shuttle.service.AuthenticationService;
import com.shuttle.ui.panels.*;

import javax.swing.*;
import java.awt.*;

/**
 * Main application frame with tabbed interface
 */
public class MainFrame extends JFrame {
    private final AuthenticationService authService;
    private JTabbedPane tabbedPane;

    public MainFrame(AuthenticationService authService) {
        this.authService = authService;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Shuttle Management System - " + authService.getCurrentUser().getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Menu bar
        createMenuBar();

        // Tabbed pane
        tabbedPane = new JTabbedPane();

        // Add tabs based on user role
        tabbedPane.addTab("Bookings", new BookingsPanel());
        tabbedPane.addTab("Map & Tracking", new MapPanel());
        tabbedPane.addTab("Vehicles & Drivers", new VehiclesDriversPanel());
        
        // Dashboard and Reports only for Managers
        if (authService.getCurrentUser().isManager()) {
            tabbedPane.addTab("Dashboard", new DashboardPanel());
            tabbedPane.addTab("Reports", new ReportsPanel());
        }

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        JLabel statusLabel = new JLabel("  Logged in as: " + authService.getCurrentUser().getFullName() + 
                                        " (" + authService.getCurrentUser().getRole() + ")");
        statusBar.add(statusLabel, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "Shuttle Management System v1.0\n\n" +
                "A comprehensive desktop application for managing\n" +
                "shuttle/taxi bookings, tracking, and reporting.\n\n" +
                "© 2024 Shuttle Management Inc.",
                "About",
                JOptionPane.INFORMATION_MESSAGE);
    }
}