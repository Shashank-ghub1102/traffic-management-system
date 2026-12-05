package com.traffic.service;

import com.traffic.dao.IncidentDAO;
import com.traffic.dao.RoadDAO;
import com.traffic.model.Incident;

import java.util.List;

/**
 * Business service layer for Incident management.
 */
public class IncidentService {

    private final IncidentDAO incidentDAO;
    private final RoadDAO roadDAO;

    public IncidentService() {
        this.incidentDAO = new IncidentDAO();
        this.roadDAO = new RoadDAO();
    }

    public List<Incident> getAllIncidents() {
        return incidentDAO.getAll();
    }

    public List<Incident> getActiveIncidents() {
        return incidentDAO.getActive();
    }

    public boolean reportIncident(Incident incident) {
        if (incident == null || incident.getRoadId() <= 0) return false;
        boolean ok = incidentDAO.insert(incident);
        if (ok) {
            // Automatically close road if critical/high severity incident
            if ("HIGH".equalsIgnoreCase(incident.getSeverity()) || "CRITICAL".equalsIgnoreCase(incident.getSeverity())) {
                roadDAO.updateStatus(incident.getRoadId(), "CLOSED");
            }
        }
        return ok;
    }

    public boolean resolveIncident(int incidentId, int roadId) {
        boolean ok = incidentDAO.resolve(incidentId);
        if (ok && roadId > 0) {
            roadDAO.updateStatus(roadId, "OPEN");
        }
        return ok;
    }

    public boolean deleteIncident(int incidentId) {
        return incidentDAO.delete(incidentId);
    }

    public int getActiveCount() {
        return incidentDAO.countActive();
    }
}
