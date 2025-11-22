// src/main/java/com/shuttle/ui/panels/DashboardPanel.java
package com.shuttle.ui.panels;

import com.shuttle.dao.BookingDAO;
import com.shuttle.dao.TripLogDAO;
import com.shuttle.dao.VehicleDAO;
import com.shuttle.entity.Booking;
import com.shuttle.entity.Vehicle;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dashboard panel with KPIs and charts
 */
public class DashboardPanel extends JPanel {
    private final TripLogDAO tripLogDAO;
    private final BookingDAO bookingDAO;
    private final VehicleDAO vehicleDAO;
    
    private JLabel totalRevenueLabel;
    private JLabel totalTripsLabel;
    private JLabel activeTripsLabel;
    private JLabel utilizationLabel;
    private JComboBox<String> dateRangeCombo;

    public DashboardPanel() {
        this.tripLogDAO = new TripLogDAO();
        this.bookingDAO = new BookingDAO();
        this.vehicleDAO = new VehicleDAO();
        
        initializeUI();
        refreshDashboard();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with date range selector
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Date Range:"));
        dateRangeCombo = new JComboBox<>(new String[]{"Last 7 Days", "Last 30 Days", "Last 90 Days", "All Time"});
        dateRangeCombo.addActionListener(e -> refreshDashboard());
        topPanel.add(dateRangeCombo);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshDashboard());
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);

        // Main content with KPIs and charts
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        
        // KPI Panel
        contentPanel.add(createKPIPanel(), BorderLayout.NORTH);
        
        // Charts Panel
        contentPanel.add(createChartsPanel(), BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createKPIPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Key Performance Indicators"));
        panel.setPreferredSize(new Dimension(0, 100));

        // Total Revenue
        JPanel revenuePanel = createKPICard("Total Revenue", "$0.00", Color.GREEN);
        totalRevenueLabel = (JLabel) revenuePanel.getComponent(1);
        panel.add(revenuePanel);

        // Total Trips
        JPanel tripsPanel = createKPICard("Total Trips", "0", Color.BLUE);
        totalTripsLabel = (JLabel) tripsPanel.getComponent(1);
        panel.add(tripsPanel);

        // Active Trips
        JPanel activePanel = createKPICard("Active Trips", "0", Color.ORANGE);
        activeTripsLabel = (JLabel) activePanel.getComponent(1);
        panel.add(activePanel);

        // Vehicle Utilization
        JPanel utilizationPanel = createKPICard("Utilization", "0%", Color.MAGENTA);
        utilizationLabel = (JLabel) utilizationPanel.getComponent(1);
        panel.add(utilizationPanel);

        return panel;
    }

    private JPanel createKPICard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);

        card.add(Box.createVerticalGlue());
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(valueLabel);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private JPanel createChartsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));

        // Revenue Line Chart
        panel.add(createRevenueChart());

        // Vehicle Utilization Pie Chart
        panel.add(createVehicleUtilizationChart());

        return panel;
    }

    private ChartPanel createRevenueChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        LocalDateTime[] dates = getDateRange();
        LocalDateTime start = dates[0];
        LocalDateTime end = dates[1];

        // Get daily revenue for the date range
        // For simplicity, we'll show some sample data
        dataset.addValue(150, "Revenue", "Day 1");
        dataset.addValue(230, "Revenue", "Day 2");
        dataset.addValue(180, "Revenue", "Day 3");
        dataset.addValue(290, "Revenue", "Day 4");
        dataset.addValue(210, "Revenue", "Day 5");
        dataset.addValue(310, "Revenue", "Day 6");
        dataset.addValue(270, "Revenue", "Day 7");

        JFreeChart chart = ChartFactory.createLineChart(
            "Revenue Trend",
            "Time Period",
            "Revenue ($)",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );

        return new ChartPanel(chart);
    }

    private ChartPanel createVehicleUtilizationChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();

        List<Vehicle> vehicles = vehicleDAO.findAll();
        int idle = 0, onTrip = 0, service = 0;

        for (Vehicle vehicle : vehicles) {
            switch (vehicle.getStatus()) {
                case "Idle":
                    idle++;
                    break;
                case "OnTrip":
                    onTrip++;
                    break;
                case "Service":
                    service++;
                    break;
            }
        }

        dataset.setValue("Idle (" + idle + ")", idle);
        dataset.setValue("On Trip (" + onTrip + ")", onTrip);
        dataset.setValue("Service (" + service + ")", service);

        JFreeChart chart = ChartFactory.createPieChart(
            "Vehicle Status Distribution",
            dataset,
            true,
            true,
            false
        );

        return new ChartPanel(chart);
    }

    private void refreshDashboard() {
        LocalDateTime[] dates = getDateRange();
        LocalDateTime start = dates[0];
        LocalDateTime end = dates[1];

        // Calculate KPIs
        BigDecimal totalRevenue = tripLogDAO.getTotalRevenue(start, end);
        totalRevenueLabel.setText("$" + totalRevenue.toString());

        List<Booking> completedBookings = bookingDAO.findByDateRange(start, end);
        long completed = completedBookings.stream()
                .filter(b -> "Completed".equals(b.getStatus()))
                .count();
        totalTripsLabel.setText(String.valueOf(completed));

        List<Booking> activeBookings = bookingDAO.findByStatus("Confirmed");
        activeTripsLabel.setText(String.valueOf(activeBookings.size()));

        // Calculate utilization
        List<Vehicle> vehicles = vehicleDAO.findAll();
        long onTrip = vehicles.stream()
                .filter(v -> "OnTrip".equals(v.getStatus()))
                .count();
        double utilization = vehicles.isEmpty() ? 0 : (onTrip * 100.0 / vehicles.size());
        utilizationLabel.setText(String.format("%.1f%%", utilization));
    }

    private LocalDateTime[] getDateRange() {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start;

        String selected = (String) dateRangeCombo.getSelectedItem();
        switch (selected) {
            case "Last 7 Days":
                start = end.minusDays(7);
                break;
            case "Last 30 Days":
                start = end.minusDays(30);
                break;
            case "Last 90 Days":
                start = end.minusDays(90);
                break;
            default: // All Time
                start = LocalDateTime.of(2020, 1, 1, 0, 0);
                break;
        }

        return new LocalDateTime[]{start, end};
    }
}