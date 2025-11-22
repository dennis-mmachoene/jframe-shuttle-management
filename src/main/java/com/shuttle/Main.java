// src/main/java/com/shuttle/Main.java
package com.shuttle;

import com.shuttle.db.DatabaseManager;
import com.shuttle.ui.LoginFrame;

import javax.swing.*;

/**
 * Main entry point for the Shuttle Management System
 */
public class Main {
    public static void main(String[] args) {
        // Initialize database
        DatabaseManager dbManager = DatabaseManager.getInstance();
        dbManager.initializeSchema();
        dbManager.loadSampleData();

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }

        // Launch application
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });

        // Add shutdown hook to close database connection
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down...");
            dbManager.close();
        }));
    }
}