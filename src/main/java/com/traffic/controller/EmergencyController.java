package com.traffic.controller;

import com.traffic.model.EmergencyVehicle;
import com.traffic.service.EmergencyService;

import java.util.List;

/**
 * Controller mediating between Swing UI and EmergencyService.
 */
public class EmergencyController {

    private final EmergencyService emergencyService = new EmergencyService();

    public List<EmergencyVehicle> getAllEmergencyVehicles() {
        return emergencyService.getAll();
    }

    public List<EmergencyVehicle> getActiveEmergencyVehicles() {
        return emergencyService.getActive();
    }

    public boolean dispatchEmergency(String type, String number, int src, int dst, String priority) {
        if (src <= 0 || dst <= 0 || number == null || number.trim().isEmpty()) return false;
        EmergencyVehicle ev = new EmergencyVehicle(
                type != null ? type : "AMBULANCE",
                number.trim().toUpperCase(),
                src,
                dst,
                priority != null ? priority : "HIGH",
                "DISPATCHED"
        );
        return emergencyService.dispatchVehicle(ev);
    }

    public boolean updateStatus(int id, String status) {
        return emergencyService.updateStatus(id, status);
    }

    public boolean deleteEmergency(int id) {
        return emergencyService.deleteVehicle(id);
    }
}
