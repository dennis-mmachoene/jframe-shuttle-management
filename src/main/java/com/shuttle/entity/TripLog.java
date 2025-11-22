// src/main/java/com/shuttle/entity/TripLog.java
package com.shuttle.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity for logging completed trips
 */
public class TripLog {
    private Integer logId;
    private Integer bookingId;
    private Integer vehicleId;
    private Integer driverId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double distance;
    private BigDecimal revenue;

    // Constructors
    public TripLog() {
    }

    public TripLog(Integer bookingId, Integer vehicleId, Integer driverId,
                   LocalDateTime startTime, LocalDateTime endTime,
                   Double distance, BigDecimal revenue) {
        this.bookingId = bookingId;
        this.vehicleId = vehicleId;
        this.driverId = driverId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.distance = distance;
        this.revenue = revenue;
    }

    // Getters and Setters
    public Integer getLogId() {
        return logId;
    }

    public void setLogId(Integer logId) {
        this.logId = logId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Integer vehicleId) {
        this.vehicleId = vehicleId;
    }

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
}