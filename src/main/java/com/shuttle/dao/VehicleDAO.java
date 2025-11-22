// src/main/java/com/shuttle/dao/VehicleDAO.java
package com.shuttle.dao;

import com.shuttle.db.DatabaseManager;
import com.shuttle.entity.Vehicle;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Vehicle entity
 */
public class VehicleDAO {
    private final Connection conn;

    public VehicleDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Get all vehicles
     */
    public List<Vehicle> findAll() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles ORDER BY reg_number";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all vehicles: " + e.getMessage());
        }
        return vehicles;
    }

    /**
     * Find vehicle by ID
     */
    public Vehicle findById(Integer id) {
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToVehicle(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding vehicle: " + e.getMessage());
        }
        return null;
    }

    /**
     * Find idle vehicles
     */
    public List<Vehicle> findIdle() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE status = 'Idle' ORDER BY reg_number";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding idle vehicles: " + e.getMessage());
        }
        return vehicles;
    }

    /**
     * Create new vehicle
     */
    public Integer create(Vehicle vehicle) {
        String sql = "INSERT INTO vehicles (reg_number, capacity, status, color, current_x, current_y, speed) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, vehicle.getRegNumber());
            pstmt.setInt(2, vehicle.getCapacity());
            pstmt.setString(3, vehicle.getStatus());
            pstmt.setString(4, vehicle.getColor());
            pstmt.setDouble(5, vehicle.getCurrentX());
            pstmt.setDouble(6, vehicle.getCurrentY());
            pstmt.setDouble(7, vehicle.getSpeed());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating vehicle: " + e.getMessage());
        }
        return null;
    }

    /**
     * Update vehicle
     */
    public boolean update(Vehicle vehicle) {
        String sql = "UPDATE vehicles SET reg_number = ?, capacity = ?, status = ?, color = ?, " +
                    "current_x = ?, current_y = ?, destination_x = ?, destination_y = ?, speed = ? " +
                    "WHERE vehicle_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, vehicle.getRegNumber());
            pstmt.setInt(2, vehicle.getCapacity());
            pstmt.setString(3, vehicle.getStatus());
            pstmt.setString(4, vehicle.getColor());
            pstmt.setDouble(5, vehicle.getCurrentX());
            pstmt.setDouble(6, vehicle.getCurrentY());
            pstmt.setDouble(7, vehicle.getDestinationX());
            pstmt.setDouble(8, vehicle.getDestinationY());
            pstmt.setDouble(9, vehicle.getSpeed());
            pstmt.setInt(10, vehicle.getVehicleId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating vehicle: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update vehicle position
     */
    public boolean updatePosition(Integer vehicleId, double x, double y) {
        String sql = "UPDATE vehicles SET current_x = ?, current_y = ? WHERE vehicle_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, x);
            pstmt.setDouble(2, y);
            pstmt.setInt(3, vehicleId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating vehicle position: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update vehicle status
     */
    public boolean updateStatus(Integer vehicleId, String status) {
        String sql = "UPDATE vehicles SET status = ? WHERE vehicle_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, vehicleId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating vehicle status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete vehicle
     */
    public boolean delete(Integer id) {
        String sql = "DELETE FROM vehicles WHERE vehicle_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting vehicle: " + e.getMessage());
            return false;
        }
    }

    /**
     * Map ResultSet to Vehicle object
     */
    private Vehicle mapResultSetToVehicle(ResultSet rs) throws SQLException {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleId(rs.getInt("vehicle_id"));
        vehicle.setRegNumber(rs.getString("reg_number"));
        vehicle.setCapacity(rs.getInt("capacity"));
        vehicle.setStatus(rs.getString("status"));
        vehicle.setColor(rs.getString("color"));
        vehicle.setCurrentX(rs.getDouble("current_x"));
        vehicle.setCurrentY(rs.getDouble("current_y"));
        vehicle.setDestinationX(rs.getDouble("destination_x"));
        vehicle.setDestinationY(rs.getDouble("destination_y"));
        vehicle.setSpeed(rs.getDouble("speed"));
        
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            vehicle.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
        }
        
        return vehicle;
    }
}