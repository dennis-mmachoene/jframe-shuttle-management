// src/main/java/com/shuttle/ui/panels/MapPanel.java
package com.shuttle.ui.panels;

import com.shuttle.dao.BookingDAO;
import com.shuttle.dao.DriverDAO;
import com.shuttle.entity.Booking;
import com.shuttle.entity.Driver;
import com.shuttle.entity.Vehicle;
import com.shuttle.service.VehicleSimulationService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel showing vehicle tracking map with simulation
 */
public class MapPanel extends JPanel {
    private final VehicleSimulationService simulationService;
    private final BookingDAO bookingDAO;
    private final DriverDAO driverDAO;
    
    private MapCanvasPanel mapCanvas;
    private JButton startButton;
    private JButton pauseButton;
    private JComboBox<String> speedCombo;
    private Timer updateTimer;
    private JPanel sidePanel;
    private JTextArea activeTripsArea;

    public MapPanel() {
        this.simulationService = new VehicleSimulationService();
        this.bookingDAO = new BookingDAO();
        this.driverDAO = new DriverDAO();
        
        initializeUI();
        startUpdateTimer();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top control panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        startButton = new JButton("Start Simulation");
        startButton.addActionListener(e -> {
            simulationService.start();
            updateButtons();
        });
        controlPanel.add(startButton);

        pauseButton = new JButton("Pause Simulation");
        pauseButton.addActionListener(e -> {
            simulationService.pause();
            updateButtons();
        });
        pauseButton.setEnabled(false);
        controlPanel.add(pauseButton);

        controlPanel.add(new JLabel("Speed:"));
        speedCombo = new JComboBox<>(new String[]{"0.5x", "1x", "2x", "5x"});
        speedCombo.setSelectedItem("1x");
        speedCombo.addActionListener(e -> {
            String selected = (String) speedCombo.getSelectedItem();
            double multiplier = Double.parseDouble(selected.replace("x", ""));
            simulationService.setSpeedMultiplier(multiplier);
        });
        controlPanel.add(speedCombo);

        add(controlPanel, BorderLayout.NORTH);

        // Map canvas
        mapCanvas = new MapCanvasPanel();
        add(mapCanvas, BorderLayout.CENTER);

        // Side panel for active trips
        sidePanel = new JPanel(new BorderLayout());
        sidePanel.setPreferredSize(new Dimension(250, 0));
        sidePanel.setBorder(BorderFactory.createTitledBorder("Active Trips"));
        
        activeTripsArea = new JTextArea();
        activeTripsArea.setEditable(false);
        activeTripsArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollPane = new JScrollPane(activeTripsArea);
        sidePanel.add(scrollPane, BorderLayout.CENTER);
        
        add(sidePanel, BorderLayout.EAST);

        // Register listener for vehicle updates
        simulationService.addListener(this::onVehiclesUpdated);
        
        updateActiveTrips();
    }

    private void startUpdateTimer() {
        updateTimer = new Timer(100, e -> {
            simulationService.updateVehiclePositions(0.1); // 100ms = 0.1s
            mapCanvas.repaint();
        });
        updateTimer.start();
    }

    private void updateButtons() {
        boolean running = simulationService.isRunning();
        startButton.setEnabled(!running);
        pauseButton.setEnabled(running);
    }

    private void onVehiclesUpdated() {
        updateActiveTrips();
    }

    private void updateActiveTrips() {
        List<Booking> confirmedBookings = bookingDAO.findByStatus("Confirmed");
        StringBuilder sb = new StringBuilder();
        
        for (Booking booking : confirmedBookings) {
            sb.append("Booking #").append(booking.getBookingId()).append("\n");
            sb.append("Passenger: ").append(booking.getPassengerName()).append("\n");
            sb.append("Vehicle: ").append(booking.getAssignedVehicleId()).append("\n");
            sb.append("Driver: ").append(booking.getAssignedDriverId()).append("\n");
            sb.append("---\n");
        }
        
        if (sb.length() == 0) {
            sb.append("No active trips");
        }
        
        activeTripsArea.setText(sb.toString());
    }

    /**
     * Custom panel for drawing the map
     */
    private class MapCanvasPanel extends JPanel {
        private final Map<Integer, Point> vehicleClickAreas = new HashMap<>();
        private static final int VEHICLE_SIZE = 20;

        public MapCanvasPanel() {
            setBackground(new Color(240, 248, 255)); // Light blue background
            
            // Mouse listener for vehicle clicks
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    for (Map.Entry<Integer, Point> entry : vehicleClickAreas.entrySet()) {
                        Point p = entry.getValue();
                        if (e.getX() >= p.x - VEHICLE_SIZE/2 && e.getX() <= p.x + VEHICLE_SIZE/2 &&
                            e.getY() >= p.y - VEHICLE_SIZE/2 && e.getY() <= p.y + VEHICLE_SIZE/2) {
                            showVehicleInfo(entry.getKey());
                            break;
                        }
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            // Draw grid
            g2d.setColor(new Color(200, 200, 200));
            int gridSize = 50;
            for (int i = 0; i < width; i += gridSize) {
                g2d.drawLine(i, 0, i, height);
            }
            for (int i = 0; i < height; i += gridSize) {
                g2d.drawLine(0, i, width, i);
            }

            // Draw coordinate labels
            g2d.setColor(Color.GRAY);
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            for (int i = 0; i < width; i += 100) {
                g2d.drawString(String.valueOf(i), i + 2, 12);
            }
            for (int i = 0; i < height; i += 100) {
                g2d.drawString(String.valueOf(i), 2, i + 12);
            }

            // Draw vehicles
            vehicleClickAreas.clear();
            List<Vehicle> vehicles = simulationService.getAllVehicles();
            
            for (Vehicle vehicle : vehicles) {
                int x = (int) vehicle.getCurrentX();
                int y = (int) vehicle.getCurrentY();

                // Ensure vehicle is within bounds
                if (x < 0 || x > width || y < 0 || y > height) {
                    continue;
                }

                vehicleClickAreas.put(vehicle.getVehicleId(), new Point(x, y));

                // Draw destination line if on trip
                if ("OnTrip".equals(vehicle.getStatus())) {
                    g2d.setColor(Color.LIGHT_GRAY);
                    g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
                    g2d.drawLine(x, y, (int) vehicle.getDestinationX(), (int) vehicle.getDestinationY());
                    g2d.setStroke(new BasicStroke(1));
                    
                    // Draw destination marker
                    g2d.setColor(Color.RED);
                    g2d.fillOval((int) vehicle.getDestinationX() - 5, (int) vehicle.getDestinationY() - 5, 10, 10);
                }

                // Draw vehicle based on status
                Color vehicleColor;
                switch (vehicle.getStatus()) {
                    case "OnTrip":
                        vehicleColor = Color.GREEN;
                        break;
                    case "Service":
                        vehicleColor = Color.ORANGE;
                        break;
                    default:
                        vehicleColor = Color.BLUE;
                }

                g2d.setColor(vehicleColor);
                Ellipse2D.Double circle = new Ellipse2D.Double(x - VEHICLE_SIZE/2, y - VEHICLE_SIZE/2, VEHICLE_SIZE, VEHICLE_SIZE);
                g2d.fill(circle);
                
                // Draw vehicle border
                g2d.setColor(Color.BLACK);
                g2d.draw(circle);

                // Draw vehicle registration
                g2d.setFont(new Font("Arial", Font.BOLD, 9));
                String label = vehicle.getRegNumber();
                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(label);
                g2d.drawString(label, x - labelWidth/2, y + VEHICLE_SIZE/2 + 12);
            }

            // Draw legend
            drawLegend(g2d, 10, height - 100);
        }

        private void drawLegend(Graphics2D g2d, int x, int y) {
            g2d.setColor(new Color(255, 255, 255, 200));
            g2d.fillRect(x, y, 150, 80);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(x, y, 150, 80);

            g2d.setFont(new Font("Arial", Font.BOLD, 11));
            g2d.drawString("Legend", x + 5, y + 15);

            int legendY = y + 30;
            
            // Idle
            g2d.setColor(Color.BLUE);
            g2d.fillOval(x + 5, legendY - 5, 10, 10);
            g2d.setColor(Color.BLACK);
            g2d.drawString("Idle", x + 20, legendY + 5);

            legendY += 20;
            // OnTrip
            g2d.setColor(Color.GREEN);
            g2d.fillOval(x + 5, legendY - 5, 10, 10);
            g2d.setColor(Color.BLACK);
            g2d.drawString("On Trip", x + 20, legendY + 5);

            legendY += 20;
            // Service
            g2d.setColor(Color.ORANGE);
            g2d.fillOval(x + 5, legendY - 5, 10, 10);
            g2d.setColor(Color.BLACK);
            g2d.drawString("Service", x + 20, legendY + 5);
        }

        private void showVehicleInfo(Integer vehicleId) {
            List<Vehicle> vehicles = simulationService.getAllVehicles();
            Vehicle vehicle = vehicles.stream()
                    .filter(v -> v.getVehicleId().equals(vehicleId))
                    .findFirst()
                    .orElse(null);

            if (vehicle != null) {
                // Find active booking for this vehicle
                List<Booking> confirmedBookings = bookingDAO.findByStatus("Confirmed");
                Booking activeBooking = confirmedBookings.stream()
                        .filter(b -> vehicle.getVehicleId().equals(b.getAssignedVehicleId()))
                        .findFirst()
                        .orElse(null);

                StringBuilder info = new StringBuilder();
                info.append("Vehicle: ").append(vehicle.getRegNumber()).append("\n");
                info.append("Color: ").append(vehicle.getColor()).append("\n");
                info.append("Status: ").append(vehicle.getStatus()).append("\n");
                info.append("Position: (").append(String.format("%.1f", vehicle.getCurrentX()))
                    .append(", ").append(String.format("%.1f", vehicle.getCurrentY())).append(")\n");
                
                if (activeBooking != null) {
                    info.append("\nActive Booking:\n");
                    info.append("ID: ").append(activeBooking.getBookingId()).append("\n");
                    info.append("Passenger: ").append(activeBooking.getPassengerName()).append("\n");
                    info.append("Pickup: ").append(activeBooking.getPickupLocationName()).append("\n");
                    info.append("Dropoff: ").append(activeBooking.getDropoffLocationName()).append("\n");
                    
                    if (activeBooking.getAssignedDriverId() != null) {
                        Driver driver = driverDAO.findById(activeBooking.getAssignedDriverId());
                        if (driver != null) {
                            info.append("Driver: ").append(driver.getName()).append("\n");
                        }
                    }
                }

                JOptionPane.showMessageDialog(this, info.toString(), "Vehicle Information", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}