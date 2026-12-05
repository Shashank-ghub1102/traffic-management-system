package com.traffic.model;

import java.sql.Timestamp;

/**
 * Simulation snapshot / audit report record.
 */
public class Report {
    private int       reportId;
    private String    reportType;       // SIMULATION_SUMMARY | INCIDENT_LOG | TRAFFIC_FLOW
    private int       totalJunctions;
    private int       totalRoads;
    private int       activeVehicles;
    private int       congestedRoads;
    private int       activeIncidents;
    private int       emergencyUnits;
    private String    notes;
    private Timestamp generatedAt;

    public Report() {}

    public Report(String reportType, int totalJunctions, int totalRoads,
                  int activeVehicles, int congestedRoads,
                  int activeIncidents, int emergencyUnits, String notes) {
        this.reportType      = reportType;
        this.totalJunctions  = totalJunctions;
        this.totalRoads      = totalRoads;
        this.activeVehicles  = activeVehicles;
        this.congestedRoads  = congestedRoads;
        this.activeIncidents = activeIncidents;
        this.emergencyUnits  = emergencyUnits;
        this.notes           = notes;
    }

    // ── Getters & Setters ────────────────────────────────────
    public int       getReportId()                  { return reportId; }
    public void      setReportId(int id)            { this.reportId = id; }
    public String    getReportType()                { return reportType; }
    public void      setReportType(String t)        { this.reportType = t; }
    public int       getTotalJunctions()            { return totalJunctions; }
    public void      setTotalJunctions(int j)       { this.totalJunctions = j; }
    public int       getTotalRoads()                { return totalRoads; }
    public void      setTotalRoads(int r)           { this.totalRoads = r; }
    public int       getActiveVehicles()            { return activeVehicles; }
    public void      setActiveVehicles(int v)       { this.activeVehicles = v; }
    public int       getCongestedRoads()            { return congestedRoads; }
    public void      setCongestedRoads(int c)       { this.congestedRoads = c; }
    public int       getActiveIncidents()           { return activeIncidents; }
    public void      setActiveIncidents(int i)      { this.activeIncidents = i; }
    public int       getEmergencyUnits()            { return emergencyUnits; }
    public void      setEmergencyUnits(int e)       { this.emergencyUnits = e; }
    public String    getNotes()                     { return notes; }
    public void      setNotes(String n)             { this.notes = n; }
    public Timestamp getGeneratedAt()               { return generatedAt; }
    public void      setGeneratedAt(Timestamp t)    { this.generatedAt = t; }
}
