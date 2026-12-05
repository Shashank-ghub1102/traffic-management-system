package com.traffic.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a directed road segment (edge in the traffic graph).
 */
public class Road {
    private int    roadId;
    private String roadName;
    private int    sourceJunction;
    private String sourceName;          // joined from junctions
    private int    destinationJunction;
    private String destinationName;     // joined from junctions
    private double distance;            // km
    private int    capacity;            // vehicles/hour
    private String roadType;            // primary | secondary | residential | tertiary
    private String status;              // OPEN | CLOSED
    private long   osmWayId;            // real OpenStreetMap way id, when known (0 = not from OSM)

    // Ordered intermediate points of the real OSM way geometry, each as {latitude, longitude}.
    // Empty/size<2 means "no intermediate geometry known" -> render as a straight line
    // between the source and destination junctions.
    private List<double[]> geometry = new ArrayList<>();

    public Road() { this.status = "OPEN"; }

    public Road(int roadId, String roadName, int src, int dst,
                double distance, int capacity, String roadType, String status) {
        this.roadId             = roadId;
        this.roadName           = roadName;
        this.sourceJunction     = src;
        this.destinationJunction = dst;
        this.distance           = distance;
        this.capacity           = capacity;
        this.roadType           = roadType;
        this.status             = status;
    }

    public Road(String roadName, int src, int dst,
                double distance, int capacity, String roadType, String status) {
        this.roadName           = roadName;
        this.sourceJunction     = src;
        this.destinationJunction = dst;
        this.distance           = distance;
        this.capacity           = capacity;
        this.roadType           = roadType;
        this.status             = status;
    }

    // ── Getters & Setters ────────────────────────────────────
    public int    getRoadId()                        { return roadId; }
    public void   setRoadId(int id)                  { this.roadId = id; }
    public String getRoadName()                      { return roadName; }
    public void   setRoadName(String n)              { this.roadName = n; }
    public int    getSourceJunction()                { return sourceJunction; }
    public void   setSourceJunction(int s)           { this.sourceJunction = s; }
    public String getSourceName()                    { return sourceName; }
    public void   setSourceName(String s)            { this.sourceName = s; }
    public int    getDestinationJunction()           { return destinationJunction; }
    public void   setDestinationJunction(int d)      { this.destinationJunction = d; }
    public String getDestinationName()               { return destinationName; }
    public void   setDestinationName(String d)       { this.destinationName = d; }
    public double getDistance()                      { return distance; }
    public void   setDistance(double d)              { this.distance = d; }
    public int    getCapacity()                      { return capacity; }
    public void   setCapacity(int c)                 { this.capacity = c; }
    public String getRoadType()                      { return roadType; }
    public void   setRoadType(String t)              { this.roadType = t; }
    public String getStatus()                        { return status; }
    public void   setStatus(String s)                { this.status = s; }
    public long   getOsmWayId()                       { return osmWayId; }
    public void   setOsmWayId(long id)               { this.osmWayId = id; }

    /** Ordered {latitude, longitude} points of the real OSM way geometry (may be empty). */
    public List<double[]> getGeometry()               { return geometry; }
    public void   setGeometry(List<double[]> geometry) {
        this.geometry = (geometry != null) ? geometry : Collections.emptyList();
    }
    public boolean hasDetailedGeometry()              { return geometry != null && geometry.size() >= 2; }

    @Override
    public String toString() {
        return roadName + " (" + sourceName + " → " + destinationName + ")";
    }
}
