package com.traffic.dao;

import com.traffic.config.DBConfig;
import com.traffic.model.Vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for simulated Vehicle CRUD and movement updates.
 */
public class VehicleDAO {

    private static final String SELECT_BASE =
        "SELECT v.vehicle_id, v.type, "
      + "v.source_junction,      j1.name AS src_name, "
      + "v.destination_junction, j2.name AS dst_name, "
      + "v.current_junction,     j3.name AS cur_name, "
      + "v.status "
      + "FROM vehicles v "
      + "LEFT JOIN junctions j1 ON v.source_junction      = j1.junction_id "
      + "LEFT JOIN junctions j2 ON v.destination_junction = j2.junction_id "
      + "LEFT JOIN junctions j3 ON v.current_junction     = j3.junction_id ";

    public List<Vehicle> getAll() {
        List<Vehicle> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             Statement  s = c.createStatement();
             ResultSet  r = s.executeQuery(SELECT_BASE + "ORDER BY v.vehicle_id")) {
            while (r.next()) list.add(map(r));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Vehicle getById(int id) {
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "WHERE v.vehicle_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) return map(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Vehicle> getActive() {
        List<Vehicle> list = new ArrayList<>();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "WHERE v.status = 'MOVING'")) {
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) list.add(map(r));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Vehicle v) {
        String sql = "INSERT INTO vehicles (type, source_junction, destination_junction, current_junction, status) VALUES (?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getType());
            ps.setInt(2, v.getSourceJunction());
            ps.setInt(3, v.getDestinationJunction());
            ps.setInt(4, v.getCurrentJunction());
            ps.setString(5, v.getStatus());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) v.setVehicleId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Vehicle v) {
        String sql = "UPDATE vehicles SET type=?, source_junction=?, destination_junction=?, current_junction=?, status=? WHERE vehicle_id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getType());
            ps.setInt(2, v.getSourceJunction());
            ps.setInt(3, v.getDestinationJunction());
            ps.setInt(4, v.getCurrentJunction());
            ps.setString(5, v.getStatus());
            ps.setInt(6, v.getVehicleId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateCurrentJunction(int vehicleId, int junctionId, String status) {
        String sql = "UPDATE vehicles SET current_junction=?, status=? WHERE vehicle_id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, junctionId);
            ps.setString(2, status);
            ps.setInt(3, vehicleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateStatus(int vehicleId, String status) {
        String sql = "UPDATE vehicles SET status=? WHERE vehicle_id=?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, vehicleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM vehicles WHERE vehicle_id = ?";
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
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM vehicles WHERE status='MOVING'")) {
            if (r.next()) return r.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Vehicle map(ResultSet r) throws SQLException {
        Vehicle v = new Vehicle(
            r.getInt("vehicle_id"),
            r.getString("type"),
            r.getInt("source_junction"),
            r.getInt("destination_junction"),
            r.getInt("current_junction"),
            r.getString("status")
        );
        v.setSourceName(r.getString("src_name"));
        v.setDestinationName(r.getString("dst_name"));
        v.setCurrentName(r.getString("cur_name"));
        return v;
    }
}
