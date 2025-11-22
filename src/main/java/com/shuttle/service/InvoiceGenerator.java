// src/main/java/com/shuttle/service/InvoiceGenerator.java
package com.shuttle.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.shuttle.entity.Booking;
import com.shuttle.entity.Driver;
import com.shuttle.entity.Vehicle;

import java.io.File;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * Service for generating PDF invoices
 */
public class InvoiceGenerator {
    private static final String COMPANY_NAME = "Shuttle Management System";
    private static final String COMPANY_ADDRESS = "123 Main Street, City, State 12345";
    private static final String COMPANY_PHONE = "555-0000";
    private static final double TAX_RATE = 0.15; // 15% tax

    /**
     * Generate invoice PDF for a booking
     */
    public File generateInvoice(Booking booking, Driver driver, Vehicle vehicle) throws FileNotFoundException {
        String fileName = "invoice_" + booking.getBookingId() + "_" + System.currentTimeMillis() + ".pdf";
        File file = new File(fileName);

        PdfWriter writer = new PdfWriter(file);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        // Company Header
        Paragraph header = new Paragraph(COMPANY_NAME)
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER);
        document.add(header);

        Paragraph address = new Paragraph(COMPANY_ADDRESS + "\nPhone: " + COMPANY_PHONE)
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(address);

        document.add(new Paragraph("\n"));

        // Invoice Title
        Paragraph title = new Paragraph("INVOICE")
                .setFontSize(16)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER);
        document.add(title);

        document.add(new Paragraph("\n"));

        // Invoice Details
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        document.add(new Paragraph("Invoice Number: INV-" + booking.getBookingId()));
        document.add(new Paragraph("Date: " + booking.getCreatedAt().format(formatter)));
        document.add(new Paragraph("Status: " + booking.getStatus()));

        document.add(new Paragraph("\n"));

        // Passenger Information
        Paragraph passengerHeader = new Paragraph("Passenger Information")
                .setFontSize(12)
                .setBold();
        document.add(passengerHeader);
        
        document.add(new Paragraph("Name: " + booking.getPassengerName()));
        document.add(new Paragraph("Contact: " + booking.getPassengerContact()));

        document.add(new Paragraph("\n"));

        // Trip Information
        Paragraph tripHeader = new Paragraph("Trip Information")
                .setFontSize(12)
                .setBold();
        document.add(tripHeader);

        document.add(new Paragraph("Pickup: " + booking.getPickupLocationName() + 
                                   " (" + String.format("%.1f, %.1f", booking.getPickupLocationX(), booking.getPickupLocationY()) + ")"));
        document.add(new Paragraph("Dropoff: " + booking.getDropoffLocationName() + 
                                   " (" + String.format("%.1f, %.1f", booking.getDropoffLocationX(), booking.getDropoffLocationY()) + ")"));
        document.add(new Paragraph("Scheduled Time: " + booking.getScheduledTime().format(formatter)));
        document.add(new Paragraph("Seats: " + booking.getSeats()));

        if (driver != null) {
            document.add(new Paragraph("Driver: " + driver.getName()));
        }
        if (vehicle != null) {
            document.add(new Paragraph("Vehicle: " + vehicle.getRegNumber() + " (" + vehicle.getColor() + ")"));
        }

        document.add(new Paragraph("\n"));

        // Fare Breakdown Table
        Paragraph fareHeader = new Paragraph("Fare Breakdown")
                .setFontSize(12)
                .setBold();
        document.add(fareHeader);

        Table table = new Table(UnitValue.createPercentArray(new float[]{3, 1}));
        table.setWidth(UnitValue.createPercentValue(100));

        // Table headers
        table.addHeaderCell("Description");
        table.addHeaderCell("Amount");

        // Fare items
        BigDecimal subtotal = booking.getFare();
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(TAX_RATE)).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal total = subtotal.add(tax);

        table.addCell("Base Fare");
        table.addCell("$" + subtotal.toString());

        table.addCell("Tax (" + (int)(TAX_RATE * 100) + "%)");
        table.addCell("$" + tax.toString());

        table.addCell(new Paragraph("Total").setBold());
        table.addCell(new Paragraph("$" + total.toString()).setBold());

        document.add(table);

        document.add(new Paragraph("\n\n"));

        // Footer
        Paragraph footer = new Paragraph("Thank you for choosing " + COMPANY_NAME + "!")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setItalic();
        document.add(footer);

        document.close();

        return file;
    }
}