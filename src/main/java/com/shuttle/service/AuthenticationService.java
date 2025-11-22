// src/main/java/com/shuttle/service/AuthenticationService.java
package com.shuttle.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.shuttle.dao.UserDAO;
import com.shuttle.entity.User;

/**
 * Service for user authentication and session management
 */
public class AuthenticationService {
    private final UserDAO userDAO;
    private User currentUser;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Authenticate user with username and password
     */
    public boolean login(String username, String password) {
        System.out.println("=== AuthService.login() called ===");
        System.out.println("Looking up user: '" + username + "'");

        User user = userDAO.findByUsername(username);
        System.out.println("User found in database: " + (user != null));

        if (user != null) {
            System.out.println("User ID: " + user.getUserId());
            System.out.println("User role: " + user.getRole());
            System.out.println(
                    "Password hash exists: " + (user.getPasswordHash() != null && !user.getPasswordHash().isEmpty()));

            try {
                BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), user.getPasswordHash());
                System.out.println("BCrypt verification completed");
                System.out.println("Password verified: " + result.verified);

                if (result.verified) {
                    currentUser = user;
                    System.out.println("Current user set successfully");
                    System.out.println("=== Login SUCCESS ===\n");
                    return true;
                } else {
                    System.out.println("Password verification FAILED");
                }
            } catch (Exception e) {
                System.out.println("BCrypt verification threw exception: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("User NOT found in database");
        }

        System.out.println("=== Login FAILED ===\n");
        return false;
    }

    /**
     * Logout current user
     */
    public void logout() {
        currentUser = null;
    }

    /**
     * Get currently logged in user
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Hash password using BCrypt
     */
    public static String hashPassword(String password) {
        return BCrypt.withDefaults().hashToString(10, password.toCharArray());
    }

    /**
     * Register new user (for testing purposes)
     */
    public boolean register(User user) {
        return userDAO.create(user);
    }
}