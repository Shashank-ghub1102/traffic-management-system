package com.traffic.controller;

import com.traffic.dao.JunctionDAO;
import com.traffic.dao.RoadDAO;
import com.traffic.dao.VehicleDAO;
import com.traffic.dao.IncidentDAO;
import com.traffic.dao.EmergencyDAO;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller aggregating KPI metrics and network status for the Executive Dashboard.
 */
public class DashboardController {

    private final JunctionDAO junctionDAO   = new JunctionDAO();
    private final RoadDAO roadDAO           = new RoadDAO();
    private final VehicleDAO vehicleDAO     = new VehicleDAO();
    private final IncidentDAO incidentDAO   = new IncidentDAO();
    private final EmergencyDAO emergencyDAO = new EmergencyDAO();

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalJunctions",   junctionDAO.count());
        stats.put("totalRoads",       roadDAO.count());
        stats.put("activeVehicles",   vehicleDAO.countActive());
        stats.put("activeIncidents",  incidentDAO.countActive());
        stats.put("activeEmergencies", emergencyDAO.countActive());
        stats.put("closedRoads",      roadDAO.countClosed());
        return stats;
    }
}
