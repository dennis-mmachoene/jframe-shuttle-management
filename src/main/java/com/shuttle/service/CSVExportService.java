// src/main/java/com/shuttle/service/CSVExportService.java
package com.shuttle.service;

import com.opencsv.CSVWriter;
import com.shuttle.entity.Booking;
import com.shuttle.entity.TripLog;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service for exporting data to CSV format
 */
public class CSVExportService {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Export bookings to CSV file
     */
    public File exportBookings(List<Booking> bookings) throws IOException {
        String fileName = "bookings_export_" + System.currentTimeMillis() + ".csv";
        File file = new File(fileName);

        try (CSVWriter writer = new CSVWriter(new FileWriter(file))) {
            // Write headers
            String[] headers = {
                "Booking ID", "Passenger Name", "Contact", "Pickup Location", 
                "Dropoff Location", "Scheduled Time", "Seats", "Fare", "Status",
                "Driver ID", "Vehicle ID", "Created At"
            };
            writer.writeNext(headers);

            // Write data
            for (Booking booking : bookings) {
                String[] data = {
                    booking.getBookingId().toString(),
                    booking.getPassengerName(),
                    booking.getPassengerContact(),
                    booking.getPickupLocationName() + " (" + 
                        String.format("%.1f,%.1f", booking.getPickupLocationX(), booking.getPickupLocationY()) + ")",
                    booking.getDropoffLocationName() + " (" + 
                        String.format("%.1f,%.1f", booking.getDropoffLocationX(), booking.getDropoffLocationY()) + ")",
                    booking.getScheduledTime().format(formatter),
                    booking.getSeats().toString(),
                    booking.getFare().toString(),
                    booking.getStatus(),
                    booking.getAssignedDriverId() != null ? booking.getAssignedDriverId().toString() : "",
                    booking.getAssignedVehicleId() != null ? booking.getAssignedVehicleId().toString() : "",
                    booking.getCreatedAt() != null ? booking.getCreatedAt().format(formatter) : ""
                };
                writer.writeNext(data);
            }
        }

        return file;
    }

    /**
     * Export trip logs to CSV file
     */
    public File exportTripLogs(List<TripLog> logs) throws IOException {
        String fileName = "trip_logs_export_" + System.currentTimeMillis() + ".csv";
        File file = new File(fileName);

        try (CSVWriter writer = new CSVWriter(new FileWriter(file))) {
            // Write headers
            String[] headers = {
                "Log ID", "Booking ID", "Vehicle ID", "Driver ID",
                "Start Time", "End Time", "Distance", "Revenue"
            };
            writer.writeNext(headers);

            // Write data
            for (TripLog log : logs) {
                String[] data = {
                    log.getLogId().toString(),
                    log.getBookingId().toString(),
                    log.getVehicleId().toString(),
                    log.getDriverId().toString(),
                    log.getStartTime() != null ? log.getStartTime().format(formatter) : "",
                    log.getEndTime() != null ? log.getEndTime().format(formatter) : "",
                    log.getDistance() != null ? log.getDistance().toString() : "",
                    log.getRevenue().toString()
                };
                writer.writeNext(data);
            }
        }

        return file;
    }
}