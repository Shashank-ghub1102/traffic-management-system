package com.traffic.model;

/**
 * Represents a road-network junction (intersection / landmark).
 * Seeded from real OSM node coordinates for the Potheri, Chennai area.
 */
public class Junction {
    private int    junctionId;
    private String name;
    private double latitude;
    private double longitude;
    private String location;
    private long   osmNodeId;   // real OpenStreetMap node id, when known (0 = not from OSM)

    public Junction() {}

    public Junction(int junctionId, String name, double latitude, double longitude, String location) {
        this.junctionId = junctionId;
        this.name       = name;
        this.latitude   = latitude;
        this.longitude  = longitude;
        this.location   = location;
    }

    public Junction(String name, double latitude, double longitude, String location) {
        this.name      = name;
        this.latitude  = latitude;
        this.longitude = longitude;
        this.location  = location;
    }

    // ── Getters & Setters ────────────────────────────────────
    public int    getJunctionId()            { return junctionId; }
    public void   setJunctionId(int id)      { this.junctionId = id; }
    public String getName()                  { return name; }
    public void   setName(String name)       { this.name = name; }
    public double getLatitude()              { return latitude; }
    public void   setLatitude(double lat)    { this.latitude = lat; }
    public double getLongitude()             { return longitude; }
    public void   setLongitude(double lon)   { this.longitude = lon; }
    public String getLocation()              { return location; }
    public void   setLocation(String loc)    { this.location = loc; }
    public long   getOsmNodeId()             { return osmNodeId; }
    public void   setOsmNodeId(long osmId)   { this.osmNodeId = osmId; }

    public String getDisplayName() {
        return displayName(name, junctionId);
    }

    public static String displayName(String value, int id) {
        if (value == null || value.isBlank() || value.trim().matches("Junction\\s+\\d+")) {
            return "J" + id;
        }
        return value.trim();
    }

    @Override
    public String toString() { return getDisplayName(); }
}
