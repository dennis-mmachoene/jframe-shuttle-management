// src/main/java/com/shuttle/entity/Booking.java
package com.shuttle.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing a passenger booking
 */
public class Booking {
    private Integer bookingId;
    private String passengerName;
    private String passengerContact;
    private double pickupLocationX;
    private double pickupLocationY;
    private String pickupLocationName;
    private double dropoffLocationX;
    private double dropoffLocationY;
    private String dropoffLocationName;
    private LocalDateTime scheduledTime;
    private Integer seats;
    private BigDecimal fare;
    private String status; // Pending, Confirmed, Completed, Cancelled
    private Integer assignedDriverId;
    private Integer assignedVehicleId;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    // Constructors
    public Booking() {
    }

    public Booking(String passengerName, String passengerContact,
                   double pickupLocationX, double pickupLocationY, String pickupLocationName,
                   double dropoffLocationX, double dropoffLocationY, String dropoffLocationName,
                   LocalDateTime scheduledTime, Integer seats) {
        this.passengerName = passengerName;
        this.passengerContact = passengerContact;
        this.pickupLocationX = pickupLocationX;
        this.pickupLocationY = pickupLocationY;
        this.pickupLocationName = pickupLocationName;
        this.dropoffLocationX = dropoffLocationX;
        this.dropoffLocationY = dropoffLocationY;
        this.dropoffLocationName = dropoffLocationName;
        this.scheduledTime = scheduledTime;
        this.seats = seats;
        this.status = "Pending";
    }

    // Getters and Setters
    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getPassengerContact() {
        return passengerContact;
    }

    public void setPassengerContact(String passengerContact) {
        this.passengerContact = passengerContact;
    }

    public double getPickupLocationX() {
        return pickupLocationX;
    }

    public void setPickupLocationX(double pickupLocationX) {
        this.pickupLocationX = pickupLocationX;
    }

    public double getPickupLocationY() {
        return pickupLocationY;
    }

    public void setPickupLocationY(double pickupLocationY) {
        this.pickupLocationY = pickupLocationY;
    }

    public String getPickupLocationName() {
        return pickupLocationName;
    }

    public void setPickupLocationName(String pickupLocationName) {
        this.pickupLocationName = pickupLocationName;
    }

    public double getDropoffLocationX() {
        return dropoffLocationX;
    }

    public void setDropoffLocationX(double dropoffLocationX) {
        this.dropoffLocationX = dropoffLocationX;
    }

    public double getDropoffLocationY() {
        return dropoffLocationY;
    }

    public void setDropoffLocationY(double dropoffLocationY) {
        this.dropoffLocationY = dropoffLocationY;
    }

    public String getDropoffLocationName() {
        return dropoffLocationName;
    }

    public void setDropoffLocationName(String dropoffLocationName) {
        this.dropoffLocationName = dropoffLocationName;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public Integer getSeats() {
        return seats;
    }

    public void setSeats(Integer seats) {
        this.seats = seats;
    }

    public BigDecimal getFare() {
        return fare;
    }

    public void setFare(BigDecimal fare) {
        this.fare = fare;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getAssignedDriverId() {
        return assignedDriverId;
    }

    public void setAssignedDriverId(Integer assignedDriverId) {
        this.assignedDriverId = assignedDriverId;
    }

    public Integer getAssignedVehicleId() {
        return assignedVehicleId;
    }

    public void setAssignedVehicleId(Integer assignedVehicleId) {
        this.assignedVehicleId = assignedVehicleId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public double calculateDistance() {
        return Math.sqrt(Math.pow(dropoffLocationX - pickupLocationX, 2) +
                        Math.pow(dropoffLocationY - pickupLocationY, 2));
    }

    @Override
    public String toString() {
        return "Booking #" + bookingId + " - " + passengerName;
    }
}