package com.traffic.controller;

import com.traffic.model.Incident;
import com.traffic.service.IncidentService;

import java.util.List;

/**
 * Controller mediating between Swing UI and IncidentService.
 */
public class IncidentController {

    private final IncidentService incidentService = new IncidentService();

    public List<Incident> getAllIncidents() {
        return incidentService.getAllIncidents();
    }

    public List<Incident> getActiveIncidents() {
        return incidentService.getActiveIncidents();
    }

    public boolean reportIncident(int roadId, String type, String severity, String description) {
        if (roadId <= 0) return false;
        Incident inc = new Incident(roadId, type, severity, "ACTIVE", description);
        return incidentService.reportIncident(inc);
    }

    public boolean resolveIncident(int incidentId, int roadId) {
        return incidentService.resolveIncident(incidentId, roadId);
    }

    public boolean deleteIncident(int incidentId) {
        return incidentService.deleteIncident(incidentId);
    }
}
