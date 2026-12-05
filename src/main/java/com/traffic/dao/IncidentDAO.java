package com.traffic.dao;

import com.traffic.config.DBConfig;
import com.traffic.model.Incident;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for Incident CRUD and resolution.
 */
public class IncidentDAO {

    private static final String SELECT_BASE =
        "SELECT i.incident_id, i.road_id, r.road_name, "
      + "i.type, i.severity, i.status, i.description, i.reported_at, i.resolved_at "
      + "FROM incidents i "
      + "JOIN roads r ON i.road_id = r.road_id ";

    public List<Incident> getAll() {
        List<Incident> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             Statement  s = c.createStatement();
             ResultSet  r = s.executeQuery(SELECT_BASE + "ORDER BY i.reported_at DESC")) {
            while (r.next()) list.add(map(r));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Incident> getActive() {
        List<Incident> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "WHERE i.status='ACTIVE' ORDER BY i.reported_at DESC")) {
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) list.add(map(r));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Incident inc) {
        String sql = "INSERT INTO incidents (road_id, type, severity, status, description) VALUES (?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, inc.getRoadId());
            ps.setString(2, inc.getType());
            ps.setString(3, inc.getSeverity());
            ps.setString(4, inc.getStatus());
            ps.setString(5, inc.getDescription());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) inc.setIncidentId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean resolve(int incidentId) {
        String sql = "UPDATE incidents SET status='RESOLVED', resolved_at=NOW() WHERE incident_id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, incidentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM incidents WHERE incident_id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int countActive() {
        try (Connection c = DBConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM incidents WHERE status='ACTIVE'")) {
            if (r.next()) return r.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Incident map(ResultSet r) throws SQLException {
        Incident inc = new Incident(
            r.getInt("incident_id"),
            r.getInt("road_id"),
            r.getString("type"),
            r.getString("severity"),
            r.getString("status"),
            r.getString("description"),
            r.getTimestamp("reported_at"),
            r.getTimestamp("resolved_at")
        );
        inc.setRoadName(r.getString("road_name"));
        return inc;
    }
}
