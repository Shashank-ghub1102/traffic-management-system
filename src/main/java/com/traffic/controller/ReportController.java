package com.traffic.controller;

import com.traffic.dao.ReportDAO;
import com.traffic.dao.JunctionDAO;
import com.traffic.dao.RoadDAO;
import com.traffic.dao.VehicleDAO;
import com.traffic.dao.IncidentDAO;
import com.traffic.dao.EmergencyDAO;
import com.traffic.model.Report;

import java.util.List;

/**
 * Controller mediating between Swing UI and ReportDAO.
 */
public class ReportController {

    private final ReportDAO reportDAO       = new ReportDAO();
    private final JunctionDAO junctionDAO   = new JunctionDAO();
    private final RoadDAO roadDAO           = new RoadDAO();
    private final VehicleDAO vehicleDAO     = new VehicleDAO();
    private final IncidentDAO incidentDAO   = new IncidentDAO();
    private final EmergencyDAO emergencyDAO = new EmergencyDAO();

    public List<Report> getAllReports() {
        return reportDAO.getAll();
    }

    public boolean generateSnapshot(String reportType, String notes) {
        int totalJ = junctionDAO.count();
        int totalR = roadDAO.count();
        int activeV = vehicleDAO.countActive();
        int closedR = roadDAO.countClosed();
        int activeI = incidentDAO.countActive();
        int activeE = emergencyDAO.countActive();

        Report report = new Report(
                reportType != null ? reportType : "TRAFFIC_SUMMARY",
                totalJ,
                totalR,
                activeV,
                closedR,
                activeI,
                activeE,
                notes != null ? notes : "Automated traffic snapshot"
        );
        return reportDAO.insert(report);
    }

    public boolean deleteReport(int id) {
        return reportDAO.delete(id);
    }
}
