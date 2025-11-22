// src/main/java/com/shuttle/dao/TripLogDAO.java
package com.shuttle.dao;

import com.shuttle.db.DatabaseManager;
import com.shuttle.entity.TripLog;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for TripLog entity
 */
public class TripLogDAO {
    private final Connection conn;

    public TripLogDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Get all trip logs
     */
    public List<TripLog> findAll() {
        List<TripLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM trip_logs ORDER BY start_time DESC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                logs.add(mapResultSetToTripLog(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all trip logs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Find trip logs by date range
     */
    public List<TripLog> findByDateRange(LocalDateTime start, LocalDateTime end) {
        List<TripLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM trip_logs WHERE start_time BETWEEN ? AND ? ORDER BY start_time DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, start.toString().replace("T", " "));
            pstmt.setString(2, end.toString().replace("T", " "));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                logs.add(mapResultSetToTripLog(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding trip logs by date range: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Find trip logs by vehicle
     */
    public List<TripLog> findByVehicle(Integer vehicleId) {
        List<TripLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM trip_logs WHERE vehicle_id = ? ORDER BY start_time DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                logs.add(mapResultSetToTripLog(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding trip logs by vehicle: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Find trip logs by driver
     */
    public List<TripLog> findByDriver(Integer driverId) {
        List<TripLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM trip_logs WHERE driver_id = ? ORDER BY start_time DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, driverId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                logs.add(mapResultSetToTripLog(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding trip logs by driver: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Create new trip log
     */
    public Integer create(TripLog log) {
        String sql = "INSERT INTO trip_logs (booking_id, vehicle_id, driver_id, start_time, end_time, distance, revenue) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, log.getBookingId());
            pstmt.setInt(2, log.getVehicleId());
            pstmt.setInt(3, log.getDriverId());
            pstmt.setString(4, log.getStartTime().toString().replace("T", " "));
            
            if (log.getEndTime() != null) {
                pstmt.setString(5, log.getEndTime().toString().replace("T", " "));
            } else {
                pstmt.setNull(5, Types.VARCHAR);
            }
            
            if (log.getDistance() != null) {
                pstmt.setDouble(6, log.getDistance());
            } else {
                pstmt.setNull(6, Types.DOUBLE);
            }
            
            pstmt.setBigDecimal(7, log.getRevenue());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating trip log: " + e.getMessage());
        }
        return null;
    }

    /**
     * Get total revenue for date range
     */
    public BigDecimal getTotalRevenue(LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT SUM(revenue) as total FROM trip_logs WHERE start_time BETWEEN ? AND ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, start.toString().replace("T", " "));
            pstmt.setString(2, end.toString().replace("T", " "));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Error getting total revenue: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    /**
     * Get revenue by vehicle
     */
    public BigDecimal getRevenueByVehicle(Integer vehicleId, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT SUM(revenue) as total FROM trip_logs " +
                    "WHERE vehicle_id = ? AND start_time BETWEEN ? AND ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, vehicleId);
            pstmt.setString(2, start.toString().replace("T", " "));
            pstmt.setString(3, end.toString().replace("T", " "));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Error getting revenue by vehicle: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    /**
     * Get revenue by driver
     */
    public BigDecimal getRevenueByDriver(Integer driverId, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT SUM(revenue) as total FROM trip_logs " +
                    "WHERE driver_id = ? AND start_time BETWEEN ? AND ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, driverId);
            pstmt.setString(2, start.toString().replace("T", " "));
            pstmt.setString(3, end.toString().replace("T", " "));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            System.err.println("Error getting revenue by driver: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    /**
     * Map ResultSet to TripLog object
     */
    private TripLog mapResultSetToTripLog(ResultSet rs) throws SQLException {
        TripLog log = new TripLog();
        log.setLogId(rs.getInt("log_id"));
        log.setBookingId(rs.getInt("booking_id"));
        log.setVehicleId(rs.getInt("vehicle_id"));
        log.setDriverId(rs.getInt("driver_id"));
        
        String startTimeStr = rs.getString("start_time");
        if (startTimeStr != null) {
            log.setStartTime(LocalDateTime.parse(startTimeStr.replace(" ", "T")));
        }
        
        String endTimeStr = rs.getString("end_time");
        if (endTimeStr != null) {
            log.setEndTime(LocalDateTime.parse(endTimeStr.replace(" ", "T")));
        }
        
        double distance = rs.getDouble("distance");
        log.setDistance(rs.wasNull() ? null : distance);
        
        BigDecimal revenue = rs.getBigDecimal("revenue");
        log.setRevenue(revenue != null ? revenue : BigDecimal.ZERO);
        
        return log;
    }
}