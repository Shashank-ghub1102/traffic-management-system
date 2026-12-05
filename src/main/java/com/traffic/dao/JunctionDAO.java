package com.traffic.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.traffic.config.DBConfig;
import com.traffic.model.Junction;

/**
 * JDBC DAO for Junction CRUD operations.
 */
public class JunctionDAO {
    // Keep database-loaded junctions inside the same Potheri/SRM study area
    // used by GraphMLRoadLoader.
    private static final double MIN_LAT = GraphMLRoadLoader.MIN_LAT;
    private static final double MAX_LAT = GraphMLRoadLoader.MAX_LAT;
    private static final double MIN_LON = GraphMLRoadLoader.MIN_LON;
    private static final double MAX_LON = GraphMLRoadLoader.MAX_LON;

    public List<Junction> getAll() {
        List<Junction> list = new ArrayList<>();
        String sql = "SELECT junction_id, name, latitude, longitude, location, osm_node_id FROM junctions ORDER BY junction_id";
        try (Connection c = DBConfig.getConnection();
             Statement  s = c.createStatement();
             ResultSet  r = s.executeQuery(sql)) {
            while (r.next()) {
                Junction junction = map(r);
                if (isWithinPotheriBounds(junction)) {
                    list.add(junction);
                }
            }
        } catch (SQLException e) {
            return GraphMLRoadLoader.loadJunctions();
        }

        if (list.isEmpty()) {
            return GraphMLRoadLoader.loadJunctions();
        }
        return list;
    }

    public Junction getById(int id) {
        String sql = "SELECT junction_id, name, latitude, longitude, location, osm_node_id FROM junctions WHERE junction_id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) return map(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Junction j) {
        String sql = "INSERT INTO junctions (name, latitude, longitude, location) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, j.getName());
            ps.setDouble(2, j.getLatitude());
            ps.setDouble(3, j.getLongitude());
            ps.setString(4, j.getLocation());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) j.setJunctionId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Junction j) {
        String sql = "UPDATE junctions SET name=?, latitude=?, longitude=?, location=? WHERE junction_id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, j.getName());
            ps.setDouble(2, j.getLatitude());
            ps.setDouble(3, j.getLongitude());
            ps.setString(4, j.getLocation());
            ps.setInt(5, j.getJunctionId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM junctions WHERE junction_id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM junctions";
        try (Connection c = DBConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            if (r.next()) return r.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<Junction> search(String keyword) {
        List<Junction> list = new ArrayList<>();
        String sql = "SELECT junction_id, name, latitude, longitude, location, osm_node_id FROM junctions "
                   + "WHERE name LIKE ? OR location LIKE ? ORDER BY junction_id";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) list.add(map(r));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private boolean isWithinPotheriBounds(Junction junction) {
        double lat = junction.getLatitude();
        double lon = junction.getLongitude();
        return lat >= MIN_LAT && lat <= MAX_LAT && lon >= MIN_LON && lon <= MAX_LON;
    }

    private Junction map(ResultSet r) throws SQLException {
        Junction junction = new Junction(
            r.getInt("junction_id"),
            r.getString("name"),
            r.getDouble("latitude"),
            r.getDouble("longitude"),
            r.getString("location")
        );
        junction.setOsmNodeId(r.getLong("osm_node_id"));
        return junction;
    }
}

