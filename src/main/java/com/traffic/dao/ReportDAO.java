package com.traffic.dao;

import com.traffic.config.DBConfig;
import com.traffic.model.Report;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO for simulation snapshot reports.
 */
public class ReportDAO {

    public List<Report> getAll() {
        List<Report> list = new ArrayList<>();
        String sql = "SELECT * FROM reports ORDER BY generated_at DESC";
        try (Connection c = DBConfig.getConnection();
             Statement  s = c.createStatement();
             ResultSet  r = s.executeQuery(sql)) {
            while (r.next()) list.add(map(r));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Report rep) {
        String sql = "INSERT INTO reports (report_type, total_junctions, total_roads, "
                   + "active_vehicles, congested_roads, active_incidents, emergency_units, notes) "
                   + "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, rep.getReportType());
            ps.setInt(2, rep.getTotalJunctions());
            ps.setInt(3, rep.getTotalRoads());
            ps.setInt(4, rep.getActiveVehicles());
            ps.setInt(5, rep.getCongestedRoads());
            ps.setInt(6, rep.getActiveIncidents());
            ps.setInt(7, rep.getEmergencyUnits());
            ps.setString(8, rep.getNotes());
            if (ps.executeUpdate() > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) rep.setReportId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM reports WHERE report_id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Report map(ResultSet r) throws SQLException {
        Report rep = new Report(
            r.getString("report_type"),
            r.getInt("total_junctions"),
            r.getInt("total_roads"),
            r.getInt("active_vehicles"),
            r.getInt("congested_roads"),
            r.getInt("active_incidents"),
            r.getInt("emergency_units"),
            r.getString("notes")
        );
        rep.setReportId(r.getInt("report_id"));
        rep.setGeneratedAt(r.getTimestamp("generated_at"));
        return rep;
    }
}
