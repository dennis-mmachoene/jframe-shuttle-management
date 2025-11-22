// src/main/java/com/shuttle/dao/BookingDAO.java
package com.shuttle.dao;

import com.shuttle.db.DatabaseManager;
import com.shuttle.entity.Booking;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Booking entity
 */
public class BookingDAO {
    private final Connection conn;

    public BookingDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Get all bookings
     */
    public List<Booking> findAll() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY scheduled_time DESC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all bookings: " + e.getMessage());
        }
        return bookings;
    }

    /**
     * Find booking by ID
     */
    public Booking findById(Integer id) {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToBooking(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding booking: " + e.getMessage());
        }
        return null;
    }

    /**
     * Find bookings by status
     */
    public List<Booking> findByStatus(String status) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE status = ? ORDER BY scheduled_time DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding bookings by status: " + e.getMessage());
        }
        return bookings;
    }

    /**
     * Find bookings by date range
     */
    public List<Booking> findByDateRange(LocalDateTime start, LocalDateTime end) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE scheduled_time BETWEEN ? AND ? ORDER BY scheduled_time DESC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, start.toString().replace("T", " "));
            pstmt.setString(2, end.toString().replace("T", " "));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding bookings by date range: " + e.getMessage());
        }
        return bookings;
    }

    /**
     * Create new booking
     */
    public Integer create(Booking booking) {
        String sql = "INSERT INTO bookings (passenger_name, passenger_contact, " +
                    "pickup_location_x, pickup_location_y, pickup_location_name, " +
                    "dropoff_location_x, dropoff_location_y, dropoff_location_name, " +
                    "scheduled_time, seats, fare, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, booking.getPassengerName());
            pstmt.setString(2, booking.getPassengerContact());
            pstmt.setDouble(3, booking.getPickupLocationX());
            pstmt.setDouble(4, booking.getPickupLocationY());
            pstmt.setString(5, booking.getPickupLocationName());
            pstmt.setDouble(6, booking.getDropoffLocationX());
            pstmt.setDouble(7, booking.getDropoffLocationY());
            pstmt.setString(8, booking.getDropoffLocationName());
            pstmt.setString(9, booking.getScheduledTime().toString().replace("T", " "));
            pstmt.setInt(10, booking.getSeats());
            pstmt.setBigDecimal(11, booking.getFare());
            pstmt.setString(12, booking.getStatus());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating booking: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Update booking
     */
    public boolean update(Booking booking) {
        String sql = "UPDATE bookings SET passenger_name = ?, passenger_contact = ?, " +
                    "pickup_location_x = ?, pickup_location_y = ?, pickup_location_name = ?, " +
                    "dropoff_location_x = ?, dropoff_location_y = ?, dropoff_location_name = ?, " +
                    "scheduled_time = ?, seats = ?, fare = ?, status = ?, " +
                    "assigned_driver_id = ?, assigned_vehicle_id = ? " +
                    "WHERE booking_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, booking.getPassengerName());
            pstmt.setString(2, booking.getPassengerContact());
            pstmt.setDouble(3, booking.getPickupLocationX());
            pstmt.setDouble(4, booking.getPickupLocationY());
            pstmt.setString(5, booking.getPickupLocationName());
            pstmt.setDouble(6, booking.getDropoffLocationX());
            pstmt.setDouble(7, booking.getDropoffLocationY());
            pstmt.setString(8, booking.getDropoffLocationName());
            pstmt.setString(9, booking.getScheduledTime().toString().replace("T", " "));
            pstmt.setInt(10, booking.getSeats());
            pstmt.setBigDecimal(11, booking.getFare());
            pstmt.setString(12, booking.getStatus());
            
            if (booking.getAssignedDriverId() != null) {
                pstmt.setInt(13, booking.getAssignedDriverId());
            } else {
                pstmt.setNull(13, Types.INTEGER);
            }
            
            if (booking.getAssignedVehicleId() != null) {
                pstmt.setInt(14, booking.getAssignedVehicleId());
            } else {
                pstmt.setNull(14, Types.INTEGER);
            }
            
            pstmt.setInt(15, booking.getBookingId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating booking: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update booking status
     */
    public boolean updateStatus(Integer bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, bookingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating booking status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Assign driver and vehicle to booking
     */
    public boolean assignResources(Integer bookingId, Integer driverId, Integer vehicleId) {
        String sql = "UPDATE bookings SET assigned_driver_id = ?, assigned_vehicle_id = ?, status = 'Confirmed' WHERE booking_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, driverId);
            pstmt.setInt(2, vehicleId);
            pstmt.setInt(3, bookingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error assigning resources: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete booking
     */
    public boolean delete(Integer id) {
        String sql = "DELETE FROM bookings WHERE booking_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting booking: " + e.getMessage());
            return false;
        }
    }

    /**
     * Map ResultSet to Booking object
     */
    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setPassengerName(rs.getString("passenger_name"));
        booking.setPassengerContact(rs.getString("passenger_contact"));
        booking.setPickupLocationX(rs.getDouble("pickup_location_x"));
        booking.setPickupLocationY(rs.getDouble("pickup_location_y"));
        booking.setPickupLocationName(rs.getString("pickup_location_name"));
        booking.setDropoffLocationX(rs.getDouble("dropoff_location_x"));
        booking.setDropoffLocationY(rs.getDouble("dropoff_location_y"));
        booking.setDropoffLocationName(rs.getString("dropoff_location_name"));
        
        String scheduledTimeStr = rs.getString("scheduled_time");
        if (scheduledTimeStr != null) {
            booking.setScheduledTime(LocalDateTime.parse(scheduledTimeStr.replace(" ", "T")));
        }
        
        booking.setSeats(rs.getInt("seats"));
        
        BigDecimal fare = rs.getBigDecimal("fare");
        booking.setFare(fare != null ? fare : BigDecimal.ZERO);
        
        booking.setStatus(rs.getString("status"));
        
        int driverId = rs.getInt("assigned_driver_id");
        booking.setAssignedDriverId(rs.wasNull() ? null : driverId);
        
        int vehicleId = rs.getInt("assigned_vehicle_id");
        booking.setAssignedVehicleId(rs.wasNull() ? null : vehicleId);
        
        String createdAtStr = rs.getString("created_at");
        if (createdAtStr != null) {
            booking.setCreatedAt(LocalDateTime.parse(createdAtStr.replace(" ", "T")));
        }
        
        String completedAtStr = rs.getString("completed_at");
        if (completedAtStr != null) {
            booking.setCompletedAt(LocalDateTime.parse(completedAtStr.replace(" ", "T")));
        }
        
        return booking;
    }
}