package com.traffic.dao;

import com.traffic.config.DBConfig;
import com.traffic.model.TrafficSignal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for TrafficSignal CRUD and state updates.
 */
public class SignalDAO {

    private static final String SELECT_BASE =
        "SELECT s.signal_id, s.junction_id, j.name AS junction_name, "
      + "s.red_time, s.yellow_time, s.green_time, s.current_state, s.is_override "
      + "FROM traffic_signals s "
      + "JOIN junctions j ON s.junction_id = j.junction_id ";

    public List<TrafficSignal> getAll() {
        List<TrafficSignal> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             Statement  s = c.createStatement();
             ResultSet  r = s.executeQuery(SELECT_BASE + "ORDER BY s.signal_id")) {
            while (r.next()) list.add(map(r));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public TrafficSignal getByJunction(int junctionId) {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "WHERE s.junction_id = ?")) {
            ps.setInt(1, junctionId);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) return map(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(TrafficSignal sig) {
        String sql = "INSERT INTO traffic_signals (junction_id, red_time, yellow_time, green_time, current_state) VALUES (?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sig.getJunctionId());
            ps.setInt(2, sig.getRedTime());
            ps.setInt(3, sig.getYellowTime());
            ps.setInt(4, sig.getGreenTime());
            ps.setString(5, sig.getCurrentState());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) sig.setSignalId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(TrafficSignal sig) {
        String sql = "UPDATE traffic_signals SET red_time=?, yellow_time=?, green_time=?, current_state=?, is_override=? WHERE signal_id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sig.getRedTime());
            ps.setInt(2, sig.getYellowTime());
            ps.setInt(3, sig.getGreenTime());
            ps.setString(4, sig.getCurrentState());
            ps.setBoolean(5, sig.isOverride());
            ps.setInt(6, sig.getSignalId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Set signal state directly by junction (used by emergency green corridor). */
    public boolean setState(int junctionId, String state, boolean isOverride) {
        String sql = "UPDATE traffic_signals SET current_state=?, is_override=? WHERE junction_id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, state);
            ps.setBoolean(2, isOverride);
            ps.setInt(3, junctionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM traffic_signals WHERE signal_id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private TrafficSignal map(ResultSet r) throws SQLException {
        TrafficSignal sig = new TrafficSignal(
            r.getInt("signal_id"),
            r.getInt("junction_id"),
            r.getInt("red_time"),
            r.getInt("yellow_time"),
            r.getInt("green_time"),
            r.getString("current_state"),
            r.getBoolean("is_override")
        );
        sig.setJunctionName(r.getString("junction_name"));
        return sig;
    }
}
