package com.traffic.model;

/**
 * Represents a simulated vehicle traversing the road network.
 * Vehicle types: CAR | BUS | BIKE | TRUCK
 * Statuses: IDLE | MOVING | ARRIVED | REROUTING
 */
public class Vehicle {
    private int    vehicleId;
    private String type;
    private int    sourceJunction;
    private String sourceName;
    private int    destinationJunction;
    private String destinationName;
    private int    currentJunction;
    private String currentName;
    private String status;

    public Vehicle() { this.status = "IDLE"; }

    public Vehicle(int vehicleId, String type, int src, int dst, int current, String status) {
        this.vehicleId           = vehicleId;
        this.type                = type;
        this.sourceJunction      = src;
        this.destinationJunction = dst;
        this.currentJunction     = current;
        this.status              = status;
    }

    public Vehicle(String type, int src, int dst, int current, String status) {
        this.type                = type;
        this.sourceJunction      = src;
        this.destinationJunction = dst;
        this.currentJunction     = current;
        this.status              = status;
    }

    // ── Getters & Setters ────────────────────────────────────
    public int    getVehicleId()                     { return vehicleId; }
    public void   setVehicleId(int id)               { this.vehicleId = id; }
    public String getType()                          { return type; }
    public void   setType(String t)                  { this.type = t; }
    public int    getSourceJunction()                { return sourceJunction; }
    public void   setSourceJunction(int s)           { this.sourceJunction = s; }
    public String getSourceName()                    { return sourceName; }
    public void   setSourceName(String s)            { this.sourceName = s; }
    public int    getDestinationJunction()           { return destinationJunction; }
    public void   setDestinationJunction(int d)      { this.destinationJunction = d; }
    public String getDestinationName()               { return destinationName; }
    public void   setDestinationName(String d)       { this.destinationName = d; }
    public int    getCurrentJunction()               { return currentJunction; }
    public void   setCurrentJunction(int c)          { this.currentJunction = c; }
    public String getCurrentName()                   { return currentName; }
    public void   setCurrentName(String c)           { this.currentName = c; }
    public String getStatus()                        { return status; }
    public void   setStatus(String s)                { this.status = s; }

    @Override
    public String toString() {
        return type + " #" + vehicleId + " [" + status + "]";
    }
}
