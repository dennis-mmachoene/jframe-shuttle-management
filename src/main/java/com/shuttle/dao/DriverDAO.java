// src/main/java/com/shuttle/dao/DriverDAO.java
package com.shuttle.dao;

import com.shuttle.db.DatabaseManager;
import com.shuttle.entity.Driver;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Driver entity
 */
public class DriverDAO {
    private final Connection conn;

    public DriverDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Get all drivers
     */
    public List<Driver> findAll() {
        List<Driver> drivers = new ArrayList<>();
        String sql = "SELECT * FROM drivers ORDER BY name";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                drivers.add(mapResultSetToDriver(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all drivers: " + e.getMessage());
        }
        return drivers;
    }

    /**
     * Find driver by ID
     */
    public Driver findById(Integer id) {
        String sql = "SELECT * FROM drivers WHERE driver_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToDriver(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding driver: " + e.getMessage());
        }
        return null;
    }

    /**
     * Find available drivers
     */
    public List<Driver> findAvailable() {
        List<Driver> drivers = new ArrayList<>();
        String sql = "SELECT * FROM drivers WHERE status = 'Available' ORDER BY name";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                drivers.add(mapResultSetToDriver(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding available drivers: " + e.getMessage());
        }
        return drivers;
    }

    /**
     * Create new driver
     */
    public Integer create(Driver driver) {
        String sql = "INSERT INTO drivers (name, phone, license_number, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, driver.getName());
            pstmt.setString(2, driver.getPhone());
            pstmt.setString(3, driver.getLicenseNumber());
            pstmt.setString(4, driver.getStatus());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating driver: " + e.getMessage());
        }
        return null;
    }

    /**
     * Update driver
     */
    public boolean update(Driver driver) {
        String sql = "UPDATE drivers SET name = ?, phone = ?, license_number = ?, status = ? WHERE driver_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, driver.getName());
            pstmt.setString(2, driver.getPhone());
            pstmt.setString(3, driver.getLicenseNumber());
            pstmt.setString(4, driver.getStatus());
            pstmt.setInt(5, driver.getDriverId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating driver: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete driver
     */
    public boolean delete(Integer id) {
        String sql = "DELETE FROM drivers WHERE driver_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting driver: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update driver status
     */
    public boolean updateStatus(Integer driverId, String status) {
        String sql = "UPDATE drivers SET status = ? WHERE driver_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, driverId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating driver status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Map ResultSet to Driver object
     */
    private Driver mapResultSetToDriver(ResultSet rs) throws SQLException {
        Driver driver = new Driver();
        driver.setDriverId(rs.getInt("driver_id"));
        driver.setName(rs.getString("name"));
        driver.setPhone(rs.getString("phone"));
        driver.setLicenseNumber(rs.getString("license_number"));
        driver.setStatus(rs.getString("status"));
        
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            driver.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
        }
        
        return driver;
    }
}