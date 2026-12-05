package com.traffic.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.traffic.config.DBConfig;
import com.traffic.model.Road;

/**
 * JDBC DAO for Road CRUD and status management.
 *
 * Every road returned by this DAO carries its real OSM way geometry (see
 * {@code road_geometry}) so the map, routing, and simulation all render the
 * exact same road shapes.
 */
public class RoadDAO {
    // Keep database-loaded roads inside the same Potheri/SRM study area.
    private static final double MIN_LAT = GraphMLRoadLoader.MIN_LAT;
    private static final double MAX_LAT = GraphMLRoadLoader.MAX_LAT;
    private static final double MIN_LON = GraphMLRoadLoader.MIN_LON;
    private static final double MAX_LON = GraphMLRoadLoader.MAX_LON;

    private static final String SELECT_BASE =
        "SELECT r.road_id, r.road_name, r.source_junction, j1.name AS src_name, "
      + "r.destination_junction, j2.name AS dst_name, "
      + "r.distance, r.capacity, r.road_type, r.status, r.osm_way_id "
      + "FROM roads r "
      + "JOIN junctions j1 ON r.source_junction      = j1.junction_id "
      + "JOIN junctions j2 ON r.destination_junction = j2.junction_id ";

    public List<Road> getAll() {
        List<Road> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             Statement  s = c.createStatement();
             ResultSet  r = s.executeQuery(SELECT_BASE + "ORDER BY r.road_id")) {
            while (r.next()) {
                Road road = map(r);
                if (isWithinPotheriBounds(road)) {
                    list.add(road);
                }
            }
            attachGeometry(c, list);
        } catch (SQLException e) {
            return GraphMLRoadLoader.loadRoads();
        }

        if (list.isEmpty()) {
            return GraphMLRoadLoader.loadRoads();
        }
        return list;
    }

    public Road getById(int id) {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "WHERE r.road_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) {
                    Road road = map(r);
                    road.setGeometry(loadGeometryMap(c, Set.of(id)).getOrDefault(id, Collections.emptyList()));
                    return road;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Road> getByStatus(String status) {
        List<Road> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "WHERE r.status = ?")) {
            ps.setString(1, status);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) list.add(map(r));
            }
            attachGeometry(c, list);
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** All OPEN roads originating from a given junction (for Dijkstra adjacency). */
    public List<Road> getOpenRoadsFrom(int sourceJunctionId) {
        List<Road> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_BASE + "WHERE r.source_junction = ? AND r.status = 'OPEN'")) {
            ps.setInt(1, sourceJunctionId);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) list.add(map(r));
            }
            attachGeometry(c, list);
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Road road) {
        String sql = "INSERT INTO roads (road_name, source_junction, destination_junction, "
                   + "distance, capacity, road_type, status) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, road.getRoadName());
            ps.setInt(2, road.getSourceJunction());
            ps.setInt(3, road.getDestinationJunction());
            ps.setDouble(4, road.getDistance());
            ps.setInt(5, road.getCapacity());
            ps.setString(6, road.getRoadType());
            ps.setString(7, road.getStatus());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) road.setRoadId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Road road) {
        String sql = "UPDATE roads SET road_name=?, source_junction=?, destination_junction=?, "
                   + "distance=?, capacity=?, road_type=?, status=? WHERE road_id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, road.getRoadName());
            ps.setInt(2, road.getSourceJunction());
            ps.setInt(3, road.getDestinationJunction());
            ps.setDouble(4, road.getDistance());
            ps.setInt(5, road.getCapacity());
            ps.setString(6, road.getRoadType());
            ps.setString(7, road.getStatus());
            ps.setInt(8, road.getRoadId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateStatus(int roadId, String status) {
        String sql = "UPDATE roads SET status = ? WHERE road_id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, roadId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM roads WHERE road_id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int count()       { return countWhere("1=1"); }
    public int countClosed() { return countWhere("status='CLOSED'"); }

    private int countWhere(String where) {
        try (Connection c = DBConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM roads WHERE " + where)) {
            if (r.next()) return r.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private boolean isWithinPotheriBounds(Road road) {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT latitude, longitude FROM junctions WHERE junction_id = ? OR junction_id = ?")) {
            ps.setInt(1, road.getSourceJunction());
            ps.setInt(2, road.getDestinationJunction());
            try (ResultSet rs = ps.executeQuery()) {
                boolean valid = false;
                while (rs.next()) {
                    double lat = rs.getDouble("latitude");
                    double lon = rs.getDouble("longitude");
                    if (lat >= MIN_LAT && lat <= MAX_LAT && lon >= MIN_LON && lon <= MAX_LON) {
                        valid = true;
                    } else {
                        return false;
                    }
                }
                return valid;
            }
        } catch (SQLException e) {
            return true;
        }
    }

    /** Fetches each road's ordered OSM geometry points and attaches them in place. */
    private void attachGeometry(Connection c, List<Road> roads) throws SQLException {
        if (roads.isEmpty()) {
            return;
        }
        Set<Integer> ids = new LinkedHashSet<>();
        for (Road r : roads) {
            ids.add(r.getRoadId());
        }
        Map<Integer, List<double[]>> geometryByRoad = loadGeometryMap(c, ids);
        for (Road r : roads) {
            r.setGeometry(geometryByRoad.getOrDefault(r.getRoadId(), Collections.emptyList()));
        }
    }

    private Map<Integer, List<double[]>> loadGeometryMap(Connection c, Set<Integer> roadIds) throws SQLException {
        Map<Integer, List<double[]>> map = new HashMap<>();
        if (roadIds.isEmpty()) {
            return map;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < roadIds.size(); i++) {
            placeholders.append(i == 0 ? "?" : ",?");
        }
        String sql = "SELECT road_id, latitude, longitude FROM road_geometry "
                   + "WHERE road_id IN (" + placeholders + ") ORDER BY road_id, seq_order";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            for (Integer id : roadIds) {
                ps.setInt(idx++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int roadId = rs.getInt("road_id");
                    map.computeIfAbsent(roadId, k -> new ArrayList<>())
                       .add(new double[]{rs.getDouble("latitude"), rs.getDouble("longitude")});
                }
            }
        }
        return map;
    }

    private Road map(ResultSet r) throws SQLException {
        Road road = new Road(
            r.getInt("road_id"),
            r.getString("road_name"),
            r.getInt("source_junction"),
            r.getInt("destination_junction"),
            r.getDouble("distance"),
            r.getInt("capacity"),
            r.getString("road_type"),
            r.getString("status")
        );
        road.setSourceName(r.getString("src_name"));
        road.setDestinationName(r.getString("dst_name"));
        road.setOsmWayId(r.getLong("osm_way_id"));
        return road;
    }
}

