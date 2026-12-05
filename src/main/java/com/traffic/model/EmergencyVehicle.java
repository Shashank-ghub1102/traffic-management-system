package com.traffic.model;

import java.sql.Timestamp;

/**
 * Emergency vehicle dispatch record (Ambulance, Fire Truck, Police).
 * Priorities: NORMAL | HIGH | CRITICAL
 * Statuses: DISPATCHED | EN_ROUTE | ARRIVED | CANCELLED
 */
public class EmergencyVehicle {
    private int       emergencyId;
    private String    vehicleType;     // AMBULANCE | FIRE_TRUCK | POLICE
    private String    vehicleNumber;
    private int       currentJunction;
    private String    currentName;
    private int       destinationJunction;
    private String    destinationName;
    private String    priority;        // NORMAL | HIGH | CRITICAL
    private String    status;
    private String    routePath;       // comma-separated junction IDs from Dijkstra
    private Timestamp dispatchedAt;
    private Timestamp resolvedAt;

    public EmergencyVehicle() {
        this.status   = "DISPATCHED";
        this.priority = "HIGH";
    }

    public EmergencyVehicle(int emergencyId, String vehicleType, String vehicleNumber,
                            int currentJunction, int destinationJunction,
                            String priority, String status, String routePath,
                            Timestamp dispatchedAt, Timestamp resolvedAt) {
        this.emergencyId         = emergencyId;
        this.vehicleType         = vehicleType;
        this.vehicleNumber       = vehicleNumber;
        this.currentJunction     = currentJunction;
        this.destinationJunction = destinationJunction;
        this.priority            = priority;
        this.status              = status;
        this.routePath           = routePath;
        this.dispatchedAt        = dispatchedAt;
        this.resolvedAt          = resolvedAt;
    }

    public EmergencyVehicle(String vehicleType, String vehicleNumber,
                            int currentJunction, int destinationJunction,
                            String priority, String status) {
        this.vehicleType         = vehicleType;
        this.vehicleNumber       = vehicleNumber;
        this.currentJunction     = currentJunction;
        this.destinationJunction = destinationJunction;
        this.priority            = priority;
        this.status              = status;
    }

    // ── Getters & Setters ────────────────────────────────────
    public int       getEmergencyId()                 { return emergencyId; }
    public void      setEmergencyId(int id)           { this.emergencyId = id; }
    public String    getVehicleType()                 { return vehicleType; }
    public void      setVehicleType(String t)         { this.vehicleType = t; }
    public String    getVehicleNumber()               { return vehicleNumber; }
    public void      setVehicleNumber(String n)       { this.vehicleNumber = n; }
    public int       getCurrentJunction()             { return currentJunction; }
    public void      setCurrentJunction(int c)        { this.currentJunction = c; }
    public String    getCurrentName()                 { return currentName; }
    public void      setCurrentName(String c)         { this.currentName = c; }
    public int       getDestinationJunction()         { return destinationJunction; }
    public void      setDestinationJunction(int d)    { this.destinationJunction = d; }
    public String    getDestinationName()             { return destinationName; }
    public void      setDestinationName(String d)     { this.destinationName = d; }
    public String    getPriority()                    { return priority; }
    public void      setPriority(String p)            { this.priority = p; }
    public String    getStatus()                      { return status; }
    public void      setStatus(String s)              { this.status = s; }
    public String    getRoutePath()                   { return routePath; }
    public void      setRoutePath(String r)           { this.routePath = r; }
    public Timestamp getDispatchedAt()                { return dispatchedAt; }
    public void      setDispatchedAt(Timestamp t)     { this.dispatchedAt = t; }
    public Timestamp getResolvedAt()                  { return resolvedAt; }
    public void      setResolvedAt(Timestamp t)       { this.resolvedAt = t; }
}
