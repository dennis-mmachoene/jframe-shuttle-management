// src/main/java/com/shuttle/ui/panels/BookingsPanel.java
package com.shuttle.ui.panels;

import com.shuttle.dao.BookingDAO;
import com.shuttle.dao.DriverDAO;
import com.shuttle.dao.VehicleDAO;
import com.shuttle.entity.Booking;
import com.shuttle.entity.Driver;
import com.shuttle.entity.Vehicle;
import com.shuttle.service.BookingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel for managing bookings
 */
public class BookingsPanel extends JPanel {
    private final BookingService bookingService;
    private final BookingDAO bookingDAO;
    private final DriverDAO driverDAO;
    private final VehicleDAO vehicleDAO;
    
    private JTable bookingsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JButton refreshButton;
    private JButton newBookingButton;
    private JButton assignButton;
    private JButton completeButton;
    private JButton cancelButton;

    public BookingsPanel() {
        this.bookingService = new BookingService();
        this.bookingDAO = new BookingDAO();
        this.driverDAO = new DriverDAO();
        this.vehicleDAO = new VehicleDAO();
        
        initializeUI();
        loadBookings();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with filters and buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        topPanel.add(new JLabel("Filter by Status:"));
        statusFilter = new JComboBox<>(new String[]{"All", "Pending", "Confirmed", "Completed", "Cancelled"});
        statusFilter.addActionListener(e -> loadBookings());
        topPanel.add(statusFilter);

        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadBookings());
        topPanel.add(refreshButton);

        newBookingButton = new JButton("New Booking");
        newBookingButton.addActionListener(e -> showNewBookingDialog());
        topPanel.add(newBookingButton);

        assignButton = new JButton("Assign Driver/Vehicle");
        assignButton.addActionListener(e -> showAssignDialog());
        topPanel.add(assignButton);

        completeButton = new JButton("Complete");
        completeButton.addActionListener(e -> completeBooking());
        topPanel.add(completeButton);

        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> cancelBooking());
        topPanel.add(cancelButton);

        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Passenger", "Contact", "Pickup", "Dropoff", 
                           "Scheduled Time", "Seats", "Fare", "Status", "Driver ID", "Vehicle ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingsTable = new JTable(tableModel);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingsTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(bookingsTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadBookings() {
        tableModel.setRowCount(0);
        List<Booking> bookings;

        String selectedStatus = (String) statusFilter.getSelectedItem();
        if ("All".equals(selectedStatus)) {
            bookings = bookingDAO.findAll();
        } else {
            bookings = bookingDAO.findByStatus(selectedStatus);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Booking booking : bookings) {
            Object[] row = {
                booking.getBookingId(),
                booking.getPassengerName(),
                booking.getPassengerContact(),
                booking.getPickupLocationName(),
                booking.getDropoffLocationName(),
                booking.getScheduledTime().format(formatter),
                booking.getSeats(),
                "$" + booking.getFare(),
                booking.getStatus(),
                booking.getAssignedDriverId() != null ? booking.getAssignedDriverId() : "",
                booking.getAssignedVehicleId() != null ? booking.getAssignedVehicleId() : ""
            };
            tableModel.addRow(row);
        }
    }

    private void showNewBookingDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "New Booking", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Form fields
        JTextField nameField = new JTextField(20);
        JTextField contactField = new JTextField(20);
        JTextField pickupNameField = new JTextField(20);
        JTextField pickupXField = new JTextField(10);
        JTextField pickupYField = new JTextField(10);
        JTextField dropoffNameField = new JTextField(20);
        JTextField dropoffXField = new JTextField(10);
        JTextField dropoffYField = new JTextField(10);
        JSpinner seatsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        JSpinner hoursSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 24, 1));

        int row = 0;

        // Passenger name
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Passenger Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        row++;

        // Contact
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Contact:"), gbc);
        gbc.gridx = 1;
        panel.add(contactField, gbc);
        row++;

        // Pickup location name
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Pickup Location:"), gbc);
        gbc.gridx = 1;
        panel.add(pickupNameField, gbc);
        row++;

        // Pickup coordinates
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Pickup X, Y:"), gbc);
        gbc.gridx = 1;
        JPanel pickupCoordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pickupCoordPanel.add(pickupXField);
        pickupCoordPanel.add(new JLabel(","));
        pickupCoordPanel.add(pickupYField);
        panel.add(pickupCoordPanel, gbc);
        row++;

        // Dropoff location name
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Dropoff Location:"), gbc);
        gbc.gridx = 1;
        panel.add(dropoffNameField, gbc);
        row++;

        // Dropoff coordinates
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Dropoff X, Y:"), gbc);
        gbc.gridx = 1;
        JPanel dropoffCoordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dropoffCoordPanel.add(dropoffXField);
        dropoffCoordPanel.add(new JLabel(","));
        dropoffCoordPanel.add(dropoffYField);
        panel.add(dropoffCoordPanel, gbc);
        row++;

        // Seats
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Seats:"), gbc);
        gbc.gridx = 1;
        panel.add(seatsSpinner, gbc);
        row++;

        // Scheduled hours from now
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Hours from now:"), gbc);
        gbc.gridx = 1;
        panel.add(hoursSpinner, gbc);
        row++;

        // Buttons
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Create Booking");
        saveButton.addActionListener(e -> {
            try {
                Booking booking = new Booking(
                    nameField.getText(),
                    contactField.getText(),
                    Double.parseDouble(pickupXField.getText()),
                    Double.parseDouble(pickupYField.getText()),
                    pickupNameField.getText(),
                    Double.parseDouble(dropoffXField.getText()),
                    Double.parseDouble(dropoffYField.getText()),
                    dropoffNameField.getText(),
                    LocalDateTime.now().plusHours((Integer) hoursSpinner.getValue()),
                    (Integer) seatsSpinner.getValue()
                );

                Integer id = bookingService.createBooking(booking);
                if (id != null) {
                    JOptionPane.showMessageDialog(dialog, "Booking created successfully! ID: " + id);
                    dialog.dispose();
                    loadBookings();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to create booking", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid coordinate values", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(cancelBtn);

        panel.add(buttonPanel, gbc);

        dialog.add(new JScrollPane(panel));
        dialog.setVisible(true);
    }

    private void showAssignDialog() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking");
            return;
        }

        Integer bookingId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Booking booking = bookingDAO.findById(bookingId);

        if (!"Pending".equals(booking.getStatus())) {
            JOptionPane.showMessageDialog(this, "Only pending bookings can be assigned");
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Assign Resources", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Driver selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Driver:"), gbc);
        
        List<Driver> availableDrivers = driverDAO.findAvailable();
        JComboBox<Driver> driverCombo = new JComboBox<>(availableDrivers.toArray(new Driver[0]));
        gbc.gridx = 1;
        panel.add(driverCombo, gbc);

        // Vehicle selection
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Vehicle:"), gbc);
        
        List<Vehicle> idleVehicles = vehicleDAO.findIdle();
        JComboBox<Vehicle> vehicleCombo = new JComboBox<>(idleVehicles.toArray(new Vehicle[0]));
        gbc.gridx = 1;
        panel.add(vehicleCombo, gbc);

        // Auto-assign button
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton autoAssignButton = new JButton("Auto-Assign Closest");
        autoAssignButton.addActionListener(e -> {
            if (bookingService.autoAssign(bookingId)) {
                JOptionPane.showMessageDialog(dialog, "Auto-assigned successfully");
                dialog.dispose();
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(dialog, "Auto-assignment failed", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        panel.add(autoAssignButton, gbc);

        // Assign button
        gbc.gridy = 3;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton assignBtn = new JButton("Assign");
        assignBtn.addActionListener(e -> {
            Driver selectedDriver = (Driver) driverCombo.getSelectedItem();
            Vehicle selectedVehicle = (Vehicle) vehicleCombo.getSelectedItem();
            
            if (selectedDriver == null || selectedVehicle == null) {
                JOptionPane.showMessageDialog(dialog, "Please select both driver and vehicle");
                return;
            }

            if (bookingService.assignResources(bookingId, selectedDriver.getDriverId(), selectedVehicle.getVehicleId())) {
                JOptionPane.showMessageDialog(dialog, "Assigned successfully");
                dialog.dispose();
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(dialog, "Assignment failed", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(assignBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(cancelBtn);

        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void completeBooking() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking");
            return;
        }

        Integer bookingId = (Integer) tableModel.getValueAt(selectedRow, 0);
        if (bookingService.completeBooking(bookingId)) {
            JOptionPane.showMessageDialog(this, "Booking completed");
            loadBookings();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to complete booking", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelBooking() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to cancel this booking?", 
                "Confirm Cancellation", 
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Integer bookingId = (Integer) tableModel.getValueAt(selectedRow, 0);
            if (bookingService.cancelBooking(bookingId)) {
                JOptionPane.showMessageDialog(this, "Booking cancelled");
                loadBookings();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to cancel booking", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}