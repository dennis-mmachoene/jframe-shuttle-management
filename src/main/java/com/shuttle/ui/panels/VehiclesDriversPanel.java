// src/main/java/com/shuttle/ui/panels/VehiclesDriversPanel.java
package com.shuttle.ui.panels;

import com.shuttle.dao.DriverDAO;
import com.shuttle.dao.VehicleDAO;
import com.shuttle.entity.Driver;
import com.shuttle.entity.Vehicle;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;

/**
 * Panel for managing vehicles and drivers
 */
public class VehiclesDriversPanel extends JPanel {
    private final VehicleDAO vehicleDAO;
    private final DriverDAO driverDAO;

    private JTable vehiclesTable;
    private DefaultTableModel vehiclesTableModel;
    private JTable driversTable;
    private DefaultTableModel driversTableModel;

    public VehiclesDriversPanel() {
        this.vehicleDAO = new VehicleDAO();
        this.driverDAO = new DriverDAO();

        initializeUI();
        loadData();
    }

    private void initializeUI() {
        setLayout(new GridLayout(2, 1, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Vehicles panel
        add(createVehiclesPanel());

        // Drivers panel
        add(createDriversPanel());
    }

    private JPanel createVehiclesPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Vehicles"));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Add Vehicle");
        addButton.addActionListener(e -> showAddVehicleDialog());
        buttonPanel.add(addButton);

        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> showEditVehicleDialog());
        buttonPanel.add(editButton);

        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteVehicle());
        buttonPanel.add(deleteButton);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadVehicles());
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.NORTH);

        // Table
        String[] columns = { "ID", "Reg Number", "Capacity", "Status", "Color", "Position", "Speed" };
        vehiclesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehiclesTable = new JTable(vehiclesTableModel);
        vehiclesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(vehiclesTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDriversPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Drivers"));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Add Driver");
        addButton.addActionListener(e -> showAddDriverDialog());
        buttonPanel.add(addButton);

        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> showEditDriverDialog());
        buttonPanel.add(editButton);

        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteDriver());
        buttonPanel.add(deleteButton);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadDrivers());
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.NORTH);

        // Table
        String[] columns = { "ID", "Name", "Phone", "License Number", "Status" };
        driversTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        driversTable = new JTable(driversTableModel);
        driversTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(driversTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadData() {
        loadVehicles();
        loadDrivers();
    }

    private void loadVehicles() {
        vehiclesTableModel.setRowCount(0);
        for (Vehicle vehicle : vehicleDAO.findAll()) {
            Object[] row = {
                    vehicle.getVehicleId(),
                    vehicle.getRegNumber(),
                    vehicle.getCapacity(),
                    vehicle.getStatus(),
                    vehicle.getColor(),
                    String.format("(%.1f, %.1f)", vehicle.getCurrentX(), vehicle.getCurrentY()),
                    vehicle.getSpeed()
            };
            vehiclesTableModel.addRow(row);
        }
    }

    private void loadDrivers() {
        driversTableModel.setRowCount(0);
        for (Driver driver : driverDAO.findAll()) {
            Object[] row = {
                    driver.getDriverId(),
                    driver.getName(),
                    driver.getPhone(),
                    driver.getLicenseNumber(),
                    driver.getStatus()
            };
            driversTableModel.addRow(row);
        }
    }

    private void showAddVehicleDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Vehicle", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField regNumberField = new JTextField(15);
        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(4, 1, 20, 1));
        JComboBox<String> statusCombo = new JComboBox<>(new String[] { "Idle", "OnTrip", "Service" });
        JTextField colorField = new JTextField(15);
        JTextField xField = new JTextField("100", 10);
        JTextField yField = new JTextField("100", 10);
        JSpinner speedSpinner = new JSpinner(new SpinnerNumberModel(2.0, 0.5, 10.0, 0.5));

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Reg Number:"), gbc);
        gbc.gridx = 1;
        panel.add(regNumberField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 1;
        panel.add(capacitySpinner, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        panel.add(statusCombo, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Color:"), gbc);
        gbc.gridx = 1;
        panel.add(colorField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Position X:"), gbc);
        gbc.gridx = 1;
        panel.add(xField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Position Y:"), gbc);
        gbc.gridx = 1;
        panel.add(yField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Speed:"), gbc);
        gbc.gridx = 1;
        panel.add(speedSpinner, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            try {
                Vehicle vehicle = new Vehicle(
                        regNumberField.getText(),
                        (Integer) capacitySpinner.getValue(),
                        (String) statusCombo.getSelectedItem(),
                        colorField.getText());
                vehicle.setCurrentX(Double.parseDouble(xField.getText()));
                vehicle.setCurrentY(Double.parseDouble(yField.getText()));
                vehicle.setSpeed((Double) speedSpinner.getValue());

                Integer id = vehicleDAO.create(vehicle);
                if (id != null) {
                    JOptionPane.showMessageDialog(dialog, "Vehicle added successfully!");
                    dialog.dispose();
                    loadVehicles();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add vehicle", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid number format", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showEditVehicleDialog() {
        int selectedRow = vehiclesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle");
            return;
        }

        Integer vehicleId = (Integer) vehiclesTableModel.getValueAt(selectedRow, 0);
        Vehicle vehicle = vehicleDAO.findById(vehicleId);

        if (vehicle == null) {
            JOptionPane.showMessageDialog(this, "Vehicle not found", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Vehicle", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField regNumberField = new JTextField(vehicle.getRegNumber(), 15);
        JSpinner capacitySpinner = new JSpinner(
                new SpinnerNumberModel(
                        (int) vehicle.getCapacity(), // current value
                        1, // min
                        20, // max
                        1 // step
                ));
        JComboBox<String> statusCombo = new JComboBox<>(new String[] { "Idle", "OnTrip", "Service" });
        statusCombo.setSelectedItem(vehicle.getStatus());
        JTextField colorField = new JTextField(vehicle.getColor(), 15);
        JSpinner speedSpinner = new JSpinner(new SpinnerNumberModel(vehicle.getSpeed(), 0.5, 10.0, 0.5));

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Reg Number:"), gbc);
        gbc.gridx = 1;
        panel.add(regNumberField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 1;
        panel.add(capacitySpinner, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        panel.add(statusCombo, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Color:"), gbc);
        gbc.gridx = 1;
        panel.add(colorField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Speed:"), gbc);
        gbc.gridx = 1;
        panel.add(speedSpinner, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            vehicle.setRegNumber(regNumberField.getText());
            vehicle.setCapacity((Integer) capacitySpinner.getValue());
            vehicle.setStatus((String) statusCombo.getSelectedItem());
            vehicle.setColor(colorField.getText());
            vehicle.setSpeed((Double) speedSpinner.getValue());

            if (vehicleDAO.update(vehicle)) {
                JOptionPane.showMessageDialog(dialog, "Vehicle updated successfully!");
                dialog.dispose();
                loadVehicles();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update vehicle", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteVehicle() {
        int selectedRow = vehiclesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this vehicle?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Integer vehicleId = (Integer) vehiclesTableModel.getValueAt(selectedRow, 0);
            if (vehicleDAO.delete(vehicleId)) {
                JOptionPane.showMessageDialog(this, "Vehicle deleted successfully!");
                loadVehicles();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete vehicle", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAddDriverDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Driver", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextField phoneField = new JTextField(20);
        JTextField licenseField = new JTextField(20);
        JComboBox<String> statusCombo = new JComboBox<>(new String[] { "Available", "OnTrip", "OffDuty" });

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("License Number:"), gbc);
        gbc.gridx = 1;
        panel.add(licenseField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        panel.add(statusCombo, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            Driver driver = new Driver(
                    nameField.getText(),
                    phoneField.getText(),
                    licenseField.getText(),
                    (String) statusCombo.getSelectedItem());

            Integer id = driverDAO.create(driver);
            if (id != null) {
                JOptionPane.showMessageDialog(dialog, "Driver added successfully!");
                dialog.dispose();
                loadDrivers();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to add driver", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showEditDriverDialog() {
        int selectedRow = driversTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a driver");
            return;
        }

        Integer driverId = (Integer) driversTableModel.getValueAt(selectedRow, 0);
        Driver driver = driverDAO.findById(driverId);

        if (driver == null) {
            JOptionPane.showMessageDialog(this, "Driver not found", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Driver", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(driver.getName(), 20);
        JTextField phoneField = new JTextField(driver.getPhone(), 20);
        JTextField licenseField = new JTextField(driver.getLicenseNumber(), 20);
        JComboBox<String> statusCombo = new JComboBox<>(new String[] { "Available", "OnTrip", "OffDuty" });
        statusCombo.setSelectedItem(driver.getStatus());

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("License Number:"), gbc);
        gbc.gridx = 1;
        panel.add(licenseField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        panel.add(statusCombo, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            driver.setName(nameField.getText());
            driver.setPhone(phoneField.getText());
            driver.setLicenseNumber(licenseField.getText());
            driver.setStatus((String) statusCombo.getSelectedItem());

            if (driverDAO.update(driver)) {
                JOptionPane.showMessageDialog(dialog, "Driver updated successfully!");
                dialog.dispose();
                loadDrivers();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update driver", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteDriver() {
        int selectedRow = driversTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a driver");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this driver?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Integer driverId = (Integer) driversTableModel.getValueAt(selectedRow, 0);
            if (driverDAO.delete(driverId)) {
                JOptionPane.showMessageDialog(this, "Driver deleted successfully!");
                loadDrivers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete driver", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}