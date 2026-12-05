package com.traffic.controller;

import com.traffic.dao.JunctionDAO;
import com.traffic.model.Junction;

import java.util.List;

/**
 * Controller mediating between Swing UI and JunctionDAO.
 */
public class JunctionController {

    private final JunctionDAO junctionDAO = new JunctionDAO();

    public List<Junction> getAllJunctions() {
        return junctionDAO.getAll();
    }

    public Junction getJunctionById(int id) {
        return junctionDAO.getById(id);
    }

    public boolean addJunction(String name, double lat, double lon, String location) {
        if (name == null || name.trim().isEmpty()) return false;
        Junction j = new Junction(name.trim(), lat, lon, location != null ? location.trim() : "");
        return junctionDAO.insert(j);
    }

    public boolean updateJunction(int id, String name, double lat, double lon, String location) {
        if (id <= 0 || name == null || name.trim().isEmpty()) return false;
        Junction j = new Junction(id, name.trim(), lat, lon, location != null ? location.trim() : "");
        return junctionDAO.update(j);
    }

    public boolean deleteJunction(int id) {
        return junctionDAO.delete(id);
    }

    public List<Junction> searchJunctions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAllJunctions();
        return junctionDAO.search(keyword.trim());
    }
}
