package com.traffic.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.traffic.config.DBConfig;
import com.traffic.model.Junction;
import com.traffic.model.Road;

/**
 * Imports the real OpenStreetMap-derived road network for the SRM / Potheri study
 * area (src/main/resources/data/potheri_chennai_network.graphml via GraphMLRoadLoader)
 * and populates the MySQL smart_traffic database.
 */
public final class NetworkImportTool {

    private NetworkImportTool() {
    }

    public static void main(String[] args) throws SQLException {
        GraphMLRoadLoader.GraphNetwork network = GraphMLRoadLoader.load();

        if (network.junctions.isEmpty()) {
            System.err.println("[IMPORT] No junctions parsed from the GraphML file. "
                    + "Verify src/main/resources/data/potheri_chennai_network.graphml exists and is readable.");
            return;
        }

        try (Connection c = DBConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                clearOperationalTables(c);
                Map<Integer, Integer> junctionIdMap = insertJunctions(c, network.junctions);
                List<Integer> roadDbIds = insertRoads(c, network.roads, junctionIdMap);
                insertSignals(c, network.junctions, junctionIdMap);
                insertSampleVehicles(c, junctionIdMap);
                insertSampleEmergencies(c, network.junctions, junctionIdMap);
                insertSampleIncidents(c, roadDbIds);
                insertInitialReport(c, network.junctions.size(), network.roads.size());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }

        System.out.println("[IMPORT] Successfully imported " + network.junctions.size()
                + " real OSM junctions and " + network.roads.size()
                + " road segments for Potheri / SRM (PIN 603203) into MySQL.");
    }

    private static void clearOperationalTables(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.execute("SET FOREIGN_KEY_CHECKS = 0");
            s.execute("DELETE FROM reports");
            s.execute("DELETE FROM emergency_vehicles");
            s.execute("DELETE FROM incidents");
            s.execute("DELETE FROM traffic_signals");
            s.execute("DELETE FROM vehicles");
            s.execute("DELETE FROM road_geometry");
            s.execute("DELETE FROM roads");
            s.execute("DELETE FROM junctions");
            s.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    private static Map<Integer, Integer> insertJunctions(Connection c, List<Junction> junctions) throws SQLException {
        Map<Integer, Integer> idMap = new HashMap<>();
        String sql = "INSERT INTO junctions (name, latitude, longitude, location, osm_node_id) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (Junction j : junctions) {
                ps.setString(1, j.getName());
                ps.setDouble(2, j.getLatitude());
                ps.setDouble(3, j.getLongitude());
                ps.setString(4, j.getLocation());
                ps.setLong(5, j.getOsmNodeId());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        idMap.put(j.getJunctionId(), keys.getInt(1));
                    }
                }
            }
        }
        return idMap;
    }

    private static List<Integer> insertRoads(Connection c, List<Road> roads, Map<Integer, Integer> junctionIdMap) throws SQLException {
        List<Integer> dbRoadIds = new ArrayList<>();
        String roadSql = "INSERT INTO roads (road_name, source_junction, destination_junction, "
                + "distance, capacity, road_type, status, osm_way_id) VALUES (?,?,?,?,?,?,?,?)";
        String geomSql = "INSERT INTO road_geometry (road_id, seq_order, latitude, longitude) VALUES (?,?,?,?)";

        try (PreparedStatement ps = c.prepareStatement(roadSql, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement gps = c.prepareStatement(geomSql)) {

            for (Road r : roads) {
                Integer src = junctionIdMap.get(r.getSourceJunction());
                Integer dst = junctionIdMap.get(r.getDestinationJunction());
                if (src == null || dst == null) {
                    continue;
                }

                ps.setString(1, r.getRoadName());
                ps.setInt(2, src);
                ps.setInt(3, dst);
                ps.setDouble(4, r.getDistance());
                ps.setInt(5, r.getCapacity());
                ps.setString(6, r.getRoadType());
                ps.setString(7, r.getStatus());
                ps.setLong(8, r.getOsmWayId());
                ps.executeUpdate();

                int dbRoadId;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    dbRoadId = keys.getInt(1);
                    dbRoadIds.add(dbRoadId);
                }

                int seq = 0;
                for (double[] point : r.getGeometry()) {
                    gps.setInt(1, dbRoadId);
                    gps.setInt(2, seq++);
                    gps.setDouble(3, point[0]);
                    gps.setDouble(4, point[1]);
                    gps.addBatch();
                }
                if (seq > 0) {
                    gps.executeBatch();
                }
            }
        }
        return dbRoadIds;
    }

    private static void insertSignals(Connection c, List<Junction> junctions, Map<Integer, Integer> junctionIdMap) throws SQLException {
        String sql = "INSERT INTO traffic_signals (junction_id, red_time, yellow_time, green_time, current_state) "
                + "VALUES (?,30,5,25,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int signalIndex = 0;
            for (Junction j : junctions) {
                Integer dbId = junctionIdMap.get(j.getJunctionId());
                if (dbId == null) {
                    continue;
                }
                if (signalIndex % 30 == 0) {
                    ps.setInt(1, dbId);
                    ps.setString(2, (signalIndex++ % 2 == 0) ? "GREEN" : "RED");
                    ps.addBatch();
                } else {
                    signalIndex++;
                }
            }
            ps.executeBatch();
        }
    }

    private static void insertSampleVehicles(Connection c, Map<Integer, Integer> junctionIdMap) throws SQLException {
        List<Integer> dbIds = new ArrayList<>(junctionIdMap.values());
        if (dbIds.size() < 2) {
            return;
        }

        Random rnd = new Random(101);
        String[] types = {"CAR", "BUS", "BIKE", "AUTO", "TRUCK"};
        String sql = "INSERT INTO vehicles (type, source_junction, destination_junction, current_junction, status) "
                + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < 18; i++) {
                int src = dbIds.get(rnd.nextInt(dbIds.size()));
                int dst = dbIds.get(rnd.nextInt(dbIds.size()));
                while (src == dst) {
                    dst = dbIds.get(rnd.nextInt(dbIds.size()));
                }
                ps.setString(1, types[i % types.length]);
                ps.setInt(2, src);
                ps.setInt(3, dst);
                ps.setInt(4, src);
                ps.setString(5, "IDLE");
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertSampleEmergencies(Connection c, List<Junction> junctions, Map<Integer, Integer> junctionIdMap) throws SQLException {
        Integer hospId = null;
        Integer stnId = null;
        for (Junction j : junctions) {
            if (j.getName().contains("Hospital")) {
                hospId = junctionIdMap.get(j.getJunctionId());
            } else if (j.getName().contains("Station")) {
                stnId = junctionIdMap.get(j.getJunctionId());
            }
        }
        if (hospId == null && !junctionIdMap.isEmpty()) hospId = junctionIdMap.values().iterator().next();
        if (stnId == null && junctionIdMap.size() > 1) stnId = new ArrayList<>(junctionIdMap.values()).get(1);

        String sql = "INSERT INTO emergency_vehicles (vehicle_type, vehicle_number, current_junction, destination_junction, priority, status) "
                + "VALUES ('AMBULANCE', 'TN-11-EM-108', ?, ?, 'CRITICAL', 'DISPATCHED')";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, hospId);
            ps.setInt(2, stnId);
            ps.executeUpdate();
        }
    }

    private static void insertSampleIncidents(Connection c, List<Integer> roadDbIds) throws SQLException {
        if (roadDbIds.isEmpty()) return;
        int targetRoad = roadDbIds.get(Math.min(5, roadDbIds.size() - 1));
        String sql = "INSERT INTO incidents (road_id, type, severity, status, description) "
                + "VALUES (?, 'WATERLOGGING', 'MEDIUM', 'ACTIVE', 'Monsoon drainage overflow near Potheri underpass - slow traffic')";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, targetRoad);
            ps.executeUpdate();
        }
    }

    private static void insertInitialReport(Connection c, int totalJunctions, int totalRoads) throws SQLException {
        String sql = "INSERT INTO reports (report_type, total_junctions, total_roads, active_vehicles, congested_roads, active_incidents, emergency_units, notes) "
                + "VALUES ('SYSTEM_INIT_REPORT', ?, ?, 18, 1, 1, 1, 'Clean OSM road network initialized for Potheri & SRM University study area.')";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, totalJunctions);
            ps.setInt(2, totalRoads);
            ps.executeUpdate();
        }
    }
}
