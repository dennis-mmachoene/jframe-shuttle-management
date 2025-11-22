// src/main/java/com/shuttle/service/VehicleSimulationService.java
package com.shuttle.service;

import com.shuttle.dao.VehicleDAO;
import com.shuttle.entity.Vehicle;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for simulating vehicle movement
 */
public class VehicleSimulationService {
    private final VehicleDAO vehicleDAO;
    private double speedMultiplier = 1.0;
    private boolean running = false;
    private List<VehicleUpdateListener> listeners = new ArrayList<>();

    public VehicleSimulationService() {
        this.vehicleDAO = new VehicleDAO();
    }

    /**
     * Interface for listening to vehicle updates
     */
    public interface VehicleUpdateListener {
        void onVehiclesUpdated();
    }

    /**
     * Add listener for vehicle updates
     */
    public void addListener(VehicleUpdateListener listener) {
        listeners.add(listener);
    }

    /**
     * Notify all listeners
     */
    private void notifyListeners() {
        for (VehicleUpdateListener listener : listeners) {
            listener.onVehiclesUpdated();
        }
    }

    /**
     * Update all vehicle positions
     */
    public void updateVehiclePositions(double deltaTime) {
        if (!running) {
            return;
        }

        List<Vehicle> vehicles = vehicleDAO.findAll();
        for (Vehicle vehicle : vehicles) {
            if ("OnTrip".equals(vehicle.getStatus())) {
                moveVehicle(vehicle, deltaTime);
            }
        }
        notifyListeners();
    }

    /**
     * Move vehicle towards its destination
     */
    private void moveVehicle(Vehicle vehicle, double deltaTime) {
        double dx = vehicle.getDestinationX() - vehicle.getCurrentX();
        double dy = vehicle.getDestinationY() - vehicle.getCurrentY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 1.0) {
            // Reached destination
            vehicle.setCurrentX(vehicle.getDestinationX());
            vehicle.setCurrentY(vehicle.getDestinationY());
            vehicleDAO.updatePosition(vehicle.getVehicleId(), vehicle.getCurrentX(), vehicle.getCurrentY());
            return;
        }

        // Move towards destination
        double moveDistance = vehicle.getSpeed() * speedMultiplier * deltaTime;
        if (moveDistance >= distance) {
            moveDistance = distance;
        }

        double ratio = moveDistance / distance;
        double newX = vehicle.getCurrentX() + dx * ratio;
        double newY = vehicle.getCurrentY() + dy * ratio;

        vehicle.setCurrentX(newX);
        vehicle.setCurrentY(newY);
        vehicleDAO.updatePosition(vehicle.getVehicleId(), newX, newY);
    }

    /**
     * Start simulation
     */
    public void start() {
        running = true;
    }

    /**
     * Pause simulation
     */
    public void pause() {
        running = false;
    }

    /**
     * Check if simulation is running
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Set speed multiplier
     */
    public void setSpeedMultiplier(double multiplier) {
        this.speedMultiplier = multiplier;
    }

    /**
     * Get speed multiplier
     */
    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    /**
     * Get all vehicles
     */
    public List<Vehicle> getAllVehicles() {
        return vehicleDAO.findAll();
    }

    /**
     * Update vehicle destination
     */
    public void setVehicleDestination(Integer vehicleId, double x, double y) {
        Vehicle vehicle = vehicleDAO.findById(vehicleId);
        if (vehicle != null) {
            vehicle.setDestinationX(x);
            vehicle.setDestinationY(y);
            vehicleDAO.update(vehicle);
        }
    }
}