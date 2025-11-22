// src/main/java/com/shuttle/ui/panels/ReportsPanel.java
package com.shuttle.ui.panels;

import com.shuttle.dao.BookingDAO;
import com.shuttle.dao.DriverDAO;
import com.shuttle.dao.TripLogDAO;
import com.shuttle.dao.VehicleDAO;
import com.shuttle.entity.Booking;
import com.shuttle.entity.Driver;
import com.shuttle.entity.TripLog;
import com.shuttle.entity.Vehicle;
import com.shuttle.service.CSVExportService;
import com.shuttle.service.InvoiceGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel for generating reports and exporting data
 */
public class ReportsPanel extends JPanel {
    private final BookingDAO bookingDAO;
    private final TripLogDAO tripLogDAO;
    private final DriverDAO driverDAO;
    private final VehicleDAO vehicleDAO;
    private final CSVExportService csvExportService;
    private final InvoiceGenerator invoiceGenerator;
    
    private JTable bookingsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> reportTypeCombo;
    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;

    public ReportsPanel() {
        this.bookingDAO = new BookingDAO();
        this.tripLogDAO = new TripLogDAO();
        this.driverDAO = new DriverDAO();
        this.vehicleDAO = new VehicleDAO();
        this.csvExportService = new CSVExportService();
        this.invoiceGenerator = new InvoiceGenerator();
        
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with filters and export buttons
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        filterPanel.add(new JLabel("Report Type:"));
        reportTypeCombo = new JComboBox<>(new String[]{"Completed Bookings", "All Bookings", "Trip Logs"});
        reportTypeCombo.addActionListener(e -> loadReport());
        filterPanel.add(reportTypeCombo);

        filterPanel.add(new JLabel("Start Date:"));
        SpinnerDateModel startModel = new SpinnerDateModel();
        startDateSpinner = new JSpinner(startModel);
        JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd");
        startDateSpinner.setEditor(startEditor);
        startDateSpinner.setPreferredSize(new Dimension(120, 25));
        filterPanel.add(startDateSpinner);

        filterPanel.add(new JLabel("End Date:"));
        SpinnerDateModel endModel = new SpinnerDateModel();
        endDateSpinner = new JSpinner(endModel);
        JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd");
        endDateSpinner.setEditor(endEditor);
        endDateSpinner.setPreferredSize(new Dimension(120, 25));
        filterPanel.add(endDateSpinner);

        JButton loadButton = new JButton("Load Report");
        loadButton.addActionListener(e -> loadReport());
        filterPanel.add(loadButton);

        topPanel.add(filterPanel, BorderLayout.NORTH);

        // Export buttons panel
        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton exportCSVButton = new JButton("Export to CSV");
        exportCSVButton.addActionListener(e -> exportToCSV());
        exportPanel.add(exportCSVButton);

        JButton generateInvoiceButton = new JButton("Generate Invoice");
        generateInvoiceButton.addActionListener(e -> generateInvoice());
        exportPanel.add(generateInvoiceButton);

        topPanel.add(exportPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Type", "Details", "Date", "Amount", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingsTable = new JTable(tableModel);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.add(new JLabel("Select a date range and report type, then click 'Load Report'"));
        add(statusBar, BorderLayout.SOUTH);
    }

    private void loadReport() {
        tableModel.setRowCount(0);
        
        LocalDate startDate = ((SpinnerDateModel) startDateSpinner.getModel()).getDate().toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate endDate = ((SpinnerDateModel) endDateSpinner.getModel()).getDate().toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        String reportType = (String) reportTypeCombo.getSelectedItem();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        if ("Completed Bookings".equals(reportType)) {
            List<Booking> bookings = bookingDAO.findByDateRange(start, end);
            for (Booking booking : bookings) {
                if ("Completed".equals(booking.getStatus())) {
                    Object[] row = {
                        booking.getBookingId(),
                        "Booking",
                        booking.getPassengerName() + " (" + booking.getPickupLocationName() + 
                            " → " + booking.getDropoffLocationName() + ")",
                        booking.getScheduledTime().format(formatter),
                        "$" + booking.getFare(),
                        booking.getStatus()
                    };
                    tableModel.addRow(row);
                }
            }
        } else if ("All Bookings".equals(reportType)) {
            List<Booking> bookings = bookingDAO.findByDateRange(start, end);
            for (Booking booking : bookings) {
                Object[] row = {
                    booking.getBookingId(),
                    "Booking",
                    booking.getPassengerName() + " (" + booking.getPickupLocationName() + 
                        " → " + booking.getDropoffLocationName() + ")",
                    booking.getScheduledTime().format(formatter),
                    "$" + booking.getFare(),
                    booking.getStatus()
                };
                tableModel.addRow(row);
            }
        } else if ("Trip Logs".equals(reportType)) {
            List<TripLog> logs = tripLogDAO.findByDateRange(start, end);
            for (TripLog log : logs) {
                Object[] row = {
                    log.getLogId(),
                    "Trip Log",
                    "Booking #" + log.getBookingId() + " - Vehicle #" + log.getVehicleId() + 
                        ", Driver #" + log.getDriverId(),
                    log.getStartTime() != null ? log.getStartTime().format(formatter) : "",
                    "$" + log.getRevenue(),
                    "Completed"
                };
                tableModel.addRow(row);
            }
        }
    }

    private void exportToCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to export. Please load a report first.");
            return;
        }

        try {
            File file;
            String reportType = (String) reportTypeCombo.getSelectedItem();
            
            if ("Trip Logs".equals(reportType)) {
                LocalDate startDate = ((SpinnerDateModel) startDateSpinner.getModel()).getDate().toInstant()
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                LocalDate endDate = ((SpinnerDateModel) endDateSpinner.getModel()).getDate().toInstant()
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                
                LocalDateTime start = startDate.atStartOfDay();
                LocalDateTime end = endDate.atTime(23, 59, 59);
                
                List<TripLog> logs = tripLogDAO.findByDateRange(start, end);
                file = csvExportService.exportTripLogs(logs);
            } else {
                LocalDate startDate = ((SpinnerDateModel) startDateSpinner.getModel()).getDate().toInstant()
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                LocalDate endDate = ((SpinnerDateModel) endDateSpinner.getModel()).getDate().toInstant()
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                
                LocalDateTime start = startDate.atStartOfDay();
                LocalDateTime end = endDate.atTime(23, 59, 59);
                
                List<Booking> bookings = bookingDAO.findByDateRange(start, end);
                file = csvExportService.exportBookings(bookings);
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "CSV file exported successfully to:\n" + file.getAbsolutePath() + "\n\nWould you like to open the containing folder?",
                    "Export Successful",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                Desktop.getDesktop().open(file.getParentFile());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to export CSV: " + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void generateInvoice() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to generate invoice");
            return;
        }

        String type = (String) tableModel.getValueAt(selectedRow, 1);
        if (!"Booking".equals(type)) {
            JOptionPane.showMessageDialog(this, "Invoices can only be generated for bookings");
            return;
        }

        Integer bookingId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Booking booking = bookingDAO.findById(bookingId);

        if (booking == null) {
            JOptionPane.showMessageDialog(this, "Booking not found", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Driver driver = null;
            if (booking.getAssignedDriverId() != null) {
                driver = driverDAO.findById(booking.getAssignedDriverId());
            }

            Vehicle vehicle = null;
            if (booking.getAssignedVehicleId() != null) {
                vehicle = vehicleDAO.findById(booking.getAssignedVehicleId());
            }

            File invoiceFile = invoiceGenerator.generateInvoice(booking, driver, vehicle);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Invoice generated successfully:\n" + invoiceFile.getAbsolutePath() + "\n\nWould you like to open it?",
                    "Invoice Generated",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                Desktop.getDesktop().open(invoiceFile);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to generate invoice: " + ex.getMessage(),
                    "Invoice Error",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}