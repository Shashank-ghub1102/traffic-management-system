package com.traffic.controller;

import com.traffic.dao.VehicleDAO;
import com.traffic.model.Vehicle;

import java.util.List;

/**
 * Controller mediating between Swing UI and VehicleDAO.
 */
public class VehicleController {

    private final VehicleDAO vehicleDAO = new VehicleDAO();

    public List<Vehicle> getAllVehicles() {
        return vehicleDAO.getAll();
    }

    public List<Vehicle> getActiveVehicles() {
        return vehicleDAO.getActive();
    }

    public boolean addVehicle(String type, int src, int dst) {
        if (src <= 0 || dst <= 0) return false;
        Vehicle v = new Vehicle(type, src, dst, src, "MOVING");
        return vehicleDAO.insert(v);
    }

    public boolean updateStatus(int id, String status) {
        return vehicleDAO.updateStatus(id, status);
    }

    public boolean deleteVehicle(int id) {
        return vehicleDAO.delete(id);
    }
}
