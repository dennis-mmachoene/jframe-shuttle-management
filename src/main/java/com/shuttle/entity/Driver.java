// src/main/java/com/shuttle/entity/Driver.java
package com.shuttle.entity;

import java.time.LocalDateTime;

/**
 * Entity representing a driver
 */
public class Driver {
    private Integer driverId;
    private String name;
    private String phone;
    private String licenseNumber;
    private String status; // Available, OnTrip, OffDuty
    private LocalDateTime createdAt;

    // Constructors
    public Driver() {
    }

    public Driver(String name, String phone, String licenseNumber, String status) {
        this.name = name;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
        this.status = status;
    }

    // Getters and Setters
    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isAvailable() {
        return "Available".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return name + " (" + licenseNumber + ")";
    }
}