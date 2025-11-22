// src/main/java/com/shuttle/db/DatabaseManager.java
package com.shuttle.db;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Manages database connections and initialization
 */
public class DatabaseManager {
    // MySQL connection configuration
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "shuttle_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root"; 
    
    private static final String DB_URL = String.format(
        "jdbc:mysql://%s:%s/%s?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
        DB_HOST, DB_PORT, DB_NAME
    );
    
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connection established to MySQL database: " + DB_NAME);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
        } catch (SQLException e) {
            System.err.println("Error getting connection: " + e.getMessage());
        }
        return connection;
    }

    /**
     * Initialize database schema
     */
    public void initializeSchema() {
        executeScriptFromResource("/db/schema.sql");
    }

    /**
     * Load sample data
     */
    public void loadSampleData() {
        // Check if data already exists
        try (Statement stmt = getConnection().createStatement()) {
            var rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
            if (rs.next() && rs.getInt("count") > 0) {
                System.out.println("Sample data already exists. Skipping seed.");
                return;
            }
        } catch (SQLException e) {
            System.err.println("Error checking existing data: " + e.getMessage());
        }
        
        executeScriptFromResource("/db/seed.sql");
    }

    /**
     * Execute SQL script from resources
     */
    private void executeScriptFromResource(String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) {
                System.err.println("Resource not found: " + resourcePath);
                return;
            }

            String sql = new BufferedReader(new InputStreamReader(is))
                    .lines()
                    .collect(Collectors.joining("\n"));

            // Split by semicolon and execute each statement
            String[] statements = sql.split(";");
            try (Statement stmt = getConnection().createStatement()) {
                for (String statement : statements) {
                    String trimmed = statement.trim();
                    if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                        try {
                            stmt.execute(trimmed);
                        } catch (SQLException e) {
                            // Ignore duplicate key errors when re-running seed script
                            if (!e.getMessage().contains("Duplicate entry")) {
                                System.err.println("Error executing statement: " + e.getMessage());
                            }
                        }
                    }
                }
                System.out.println("Executed script: " + resourcePath);
            }
        } catch (IOException | SQLException e) {
            System.err.println("Error executing script " + resourcePath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Close database connection
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}