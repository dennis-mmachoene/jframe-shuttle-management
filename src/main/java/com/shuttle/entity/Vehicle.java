// src/main/java/com/shuttle/entity/Vehicle.java
package com.shuttle.entity;

import java.time.LocalDateTime;

/**
 * Entity representing a vehicle with position tracking
 */
public class Vehicle {
    private Integer vehicleId;
    private String regNumber;
    private Integer capacity;
    private String status; // Idle, OnTrip, Service
    private String color;
    private double currentX;
    private double currentY;
    private double destinationX;
    private double destinationY;
    private double speed; // units per second
    private LocalDateTime createdAt;

    // Constructors
    public Vehicle() {
    }

    public Vehicle(String regNumber, Integer capacity, String status, String color) {
        this.regNumber = regNumber;
        this.capacity = capacity;
        this.status = status;
        this.color = color;
        this.speed = 2.0;
    }

    // Getters and Setters
    public Integer getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Integer vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getRegNumber() {
        return regNumber;
    }

    public void setRegNumber(String regNumber) {
        this.regNumber = regNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getCurrentX() {
        return currentX;
    }

    public void setCurrentX(double currentX) {
        this.currentX = currentX;
    }

    public double getCurrentY() {
        return currentY;
    }

    public void setCurrentY(double currentY) {
        this.currentY = currentY;
    }

    public double getDestinationX() {
        return destinationX;
    }

    public void setDestinationX(double destinationX) {
        this.destinationX = destinationX;
    }

    public double getDestinationY() {
        return destinationY;
    }

    public void setDestinationY(double destinationY) {
        this.destinationY = destinationY;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isIdle() {
        return "Idle".equalsIgnoreCase(status);
    }

    public boolean hasReachedDestination() {
        double distance = Math.sqrt(Math.pow(destinationX - currentX, 2) + 
                                   Math.pow(destinationY - currentY, 2));
        return distance < 1.0; // threshold
    }

    @Override
    public String toString() {
        return regNumber + " (" + color + ")";
    }
}