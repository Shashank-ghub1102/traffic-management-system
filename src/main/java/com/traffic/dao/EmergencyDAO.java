package com.traffic.dao;

import com.traffic.config.DBConfig;
import com.traffic.model.EmergencyVehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for Emergency Vehicle dispatch CRUD.
 */
public class EmergencyDAO {

    private static final String SELECT_BASE =
        "SELECT e.emergency_id, e.vehicle_type, e.vehicle_number, "
      + "e.current_junction,     j1.name AS cur_name, "
      + "e.destination_junction, j2.name AS dst_name, "
      + "e.priority, e.status, e.route_path, e.dispatched_at, e.resolved_at "
      + "FROM emergency_vehicles e "
      + "LEFT JOIN junctions j1 ON e.current_junction     = j1.junction_id "
      + "LEFT JOIN junctions j2 ON e.destination_junction = j2.junction_id ";

    public List<EmergencyVehicle> getAll() {
        List<EmergencyVehicle> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             Statement  s = c.createStatement();
             ResultSet  r = s.executeQuery(SELECT_BASE + "ORDER BY e.dispatched_at DESC")) {
            while (r.next()) list.add(map(r));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<EmergencyVehicle> getActive() {
        List<EmergencyVehicle> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_BASE + "WHERE e.status IN ('DISPATCHED','EN_ROUTE') ORDER BY e.dispatched_at DESC")) {
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) list.add(map(r));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(EmergencyVehicle ev) {
        String sql = "INSERT INTO emergency_vehicles "
                   + "(vehicle_type, vehicle_number, current_junction, destination_junction, priority, status, route_path) "
                   + "VALUES (?,?,?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ev.getVehicleType());
            ps.setString(2, ev.getVehicleNumber());
            ps.setInt(3, ev.getCurrentJunction());
            ps.setInt(4, ev.getDestinationJunction());
            ps.setString(5, ev.getPriority());
            ps.setString(6, ev.getStatus());
            ps.setString(7, ev.getRoutePath());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) ev.setEmergencyId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateStatus(int emergencyId, String status) {
        String sql = "UPDATE emergency_vehicles SET status=?, resolved_at = IF(?='ARRIVED' OR ?='CANCELLED', NOW(), resolved_at) WHERE emergency_id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, status);
            ps.setString(3, status);
            ps.setInt(4, emergencyId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM emergency_vehicles WHERE emergency_id = ?";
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
             ResultSet r = s.executeQuery(
                     "SELECT COUNT(*) FROM emergency_vehicles WHERE status IN ('DISPATCHED','EN_ROUTE')")) {
            if (r.next()) return r.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private EmergencyVehicle map(ResultSet r) throws SQLException {
        EmergencyVehicle ev = new EmergencyVehicle(
            r.getInt("emergency_id"),
            r.getString("vehicle_type"),
            r.getString("vehicle_number"),
            r.getInt("current_junction"),
            r.getInt("destination_junction"),
            r.getString("priority"),
            r.getString("status"),
            r.getString("route_path"),
            r.getTimestamp("dispatched_at"),
            r.getTimestamp("resolved_at")
        );
        ev.setCurrentName(r.getString("cur_name"));
        ev.setDestinationName(r.getString("dst_name"));
        return ev;
    }
}
