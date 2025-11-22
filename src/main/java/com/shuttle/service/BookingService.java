// src/main/java/com/shuttle/service/BookingService.java
package com.shuttle.service;

import com.shuttle.dao.BookingDAO;
import com.shuttle.dao.DriverDAO;
import com.shuttle.dao.VehicleDAO;
import com.shuttle.entity.Booking;
import com.shuttle.entity.Driver;
import com.shuttle.entity.Vehicle;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing bookings and calculating fares
 */
public class BookingService {
    private final BookingDAO bookingDAO;
    private final DriverDAO driverDAO;
    private final VehicleDAO vehicleDAO;
    
    // Fare calculation constants
    private static final double BASE_FARE = 5.00;
    private static final double RATE_PER_UNIT = 0.50;
    private static final double SEAT_MULTIPLIER = 1.2;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.driverDAO = new DriverDAO();
        this.vehicleDAO = new VehicleDAO();
    }

    /**
     * Calculate estimated fare based on distance and seats
     */
    public BigDecimal calculateFare(double distance, int seats) {
        double fare = BASE_FARE + (distance * RATE_PER_UNIT);
        if (seats > 1) {
            fare *= (1 + (seats - 1) * (SEAT_MULTIPLIER - 1));
        }
        return BigDecimal.valueOf(fare).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Create a new booking with auto-calculated fare
     */
    public Integer createBooking(Booking booking) {
        double distance = booking.calculateDistance();
        BigDecimal fare = calculateFare(distance, booking.getSeats());
        booking.setFare(fare);
        return bookingDAO.create(booking);
    }

    /**
     * Update existing booking
     */
    public boolean updateBooking(Booking booking) {
        return bookingDAO.update(booking);
    }

    /**
     * Cancel booking
     */
    public boolean cancelBooking(Integer bookingId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking != null) {
            // Release assigned resources
            if (booking.getAssignedDriverId() != null) {
                driverDAO.updateStatus(booking.getAssignedDriverId(), "Available");
            }
            if (booking.getAssignedVehicleId() != null) {
                vehicleDAO.updateStatus(booking.getAssignedVehicleId(), "Idle");
            }
            return bookingDAO.updateStatus(bookingId, "Cancelled");
        }
        return false;
    }

    /**
     * Complete booking
     */
    public boolean completeBooking(Integer bookingId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking != null && "Confirmed".equals(booking.getStatus())) {
            // Release resources
            if (booking.getAssignedDriverId() != null) {
                driverDAO.updateStatus(booking.getAssignedDriverId(), "Available");
            }
            if (booking.getAssignedVehicleId() != null) {
                vehicleDAO.updateStatus(booking.getAssignedVehicleId(), "Idle");
            }
            return bookingDAO.updateStatus(bookingId, "Completed");
        }
        return false;
    }

    /**
     * Assign driver and vehicle to booking
     */
    public boolean assignResources(Integer bookingId, Integer driverId, Integer vehicleId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            return false;
        }

        Driver driver = driverDAO.findById(driverId);
        Vehicle vehicle = vehicleDAO.findById(vehicleId);

        if (driver != null && vehicle != null && driver.isAvailable() && vehicle.isIdle()) {
            boolean success = bookingDAO.assignResources(bookingId, driverId, vehicleId);
            if (success) {
                driverDAO.updateStatus(driverId, "OnTrip");
                vehicleDAO.updateStatus(vehicleId, "OnTrip");
                
                // Set vehicle destination to pickup location
                vehicle.setDestinationX(booking.getPickupLocationX());
                vehicle.setDestinationY(booking.getPickupLocationY());
                vehicleDAO.update(vehicle);
            }
            return success;
        }
        return false;
    }

    /**
     * Find closest available driver to a location
     */
    public Driver findClosestAvailableDriver(double x, double y) {
        List<Driver> availableDrivers = driverDAO.findAvailable();
        // For simplicity, just return the first available driver
        // In a real system, you would calculate distances
        return availableDrivers.isEmpty() ? null : availableDrivers.get(0);
    }

    /**
     * Find closest available vehicle to a location
     */
    public Vehicle findClosestAvailableVehicle(double x, double y) {
        List<Vehicle> idleVehicles = vehicleDAO.findIdle();
        if (idleVehicles.isEmpty()) {
            return null;
        }

        Vehicle closest = null;
        double minDistance = Double.MAX_VALUE;

        for (Vehicle vehicle : idleVehicles) {
            double distance = Math.sqrt(Math.pow(vehicle.getCurrentX() - x, 2) +
                                       Math.pow(vehicle.getCurrentY() - y, 2));
            if (distance < minDistance) {
                minDistance = distance;
                closest = vehicle;
            }
        }
        return closest;
    }

    /**
     * Auto-assign closest available resources to a booking
     */
    public boolean autoAssign(Integer bookingId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            return false;
        }

        Vehicle vehicle = findClosestAvailableVehicle(booking.getPickupLocationX(), 
                                                      booking.getPickupLocationY());
        if (vehicle == null) {
            return false;
        }

        List<Driver> availableDrivers = driverDAO.findAvailable();
        if (availableDrivers.isEmpty()) {
            return false;
        }

        return assignResources(bookingId, availableDrivers.get(0).getDriverId(), 
                             vehicle.getVehicleId());
    }

    // Getter methods for DAOs
    public List<Booking> getAllBookings() {
        return bookingDAO.findAll();
    }

    public List<Booking> getBookingsByStatus(String status) {
        return bookingDAO.findByStatus(status);
    }

    public List<Booking> getBookingsByDateRange(LocalDateTime start, LocalDateTime end) {
        return bookingDAO.findByDateRange(start, end);
    }

    public Booking getBookingById(Integer id) {
        return bookingDAO.findById(id);
    }
}