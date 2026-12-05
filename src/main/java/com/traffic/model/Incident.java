package com.traffic.model;

import java.sql.Timestamp;

/**
 * Road incident (Accident, Breakdown, Road Block, Construction).
 * When an ACTIVE road-blocking incident is created the corresponding road is CLOSED.
 */
public class Incident {
    private int       incidentId;
    private int       roadId;
    private String    roadName;
    private String    type;         // ACCIDENT | BREAKDOWN | ROAD_BLOCK | CONSTRUCTION
    private String    severity;     // LOW | MEDIUM | HIGH | CRITICAL
    private String    status;       // ACTIVE | RESOLVED
    private String    description;
    private Timestamp reportedAt;
    private Timestamp resolvedAt;

    public Incident() { this.status = "ACTIVE"; }

    public Incident(int incidentId, int roadId, String type, String severity,
                    String status, String description, Timestamp reportedAt, Timestamp resolvedAt) {
        this.incidentId  = incidentId;
        this.roadId      = roadId;
        this.type        = type;
        this.severity    = severity;
        this.status      = status;
        this.description = description;
        this.reportedAt  = reportedAt;
        this.resolvedAt  = resolvedAt;
    }

    public Incident(int roadId, String type, String severity, String status, String description) {
        this.roadId      = roadId;
        this.type        = type;
        this.severity    = severity;
        this.status      = status;
        this.description = description;
    }

    // ── Getters & Setters ────────────────────────────────────
    public int       getIncidentId()                { return incidentId; }
    public void      setIncidentId(int id)          { this.incidentId = id; }
    public int       getRoadId()                    { return roadId; }
    public void      setRoadId(int r)               { this.roadId = r; }
    public String    getRoadName()                  { return roadName; }
    public void      setRoadName(String r)          { this.roadName = r; }
    public String    getType()                      { return type; }
    public void      setType(String t)              { this.type = t; }
    public String    getSeverity()                  { return severity; }
    public void      setSeverity(String s)          { this.severity = s; }
    public String    getStatus()                    { return status; }
    public void      setStatus(String s)            { this.status = s; }
    public String    getDescription()               { return description; }
    public void      setDescription(String d)       { this.description = d; }
    public Timestamp getReportedAt()                { return reportedAt; }
    public void      setReportedAt(Timestamp t)     { this.reportedAt = t; }
    public Timestamp getResolvedAt()                { return resolvedAt; }
    public void      setResolvedAt(Timestamp t)     { this.resolvedAt = t; }
}
