package com.traffic.controller;

import com.traffic.dao.RoadDAO;
import com.traffic.model.Road;

import java.util.List;

/**
 * Controller mediating between Swing UI and RoadDAO.
 */
public class RoadController {

    private final RoadDAO roadDAO = new RoadDAO();

    public List<Road> getAllRoads() {
        return roadDAO.getAll();
    }

    public Road getRoadById(int id) {
        return roadDAO.getById(id);
    }

    public boolean addRoad(String name, int src, int dst, double dist, int cap, String type, String status) {
        if (src <= 0 || dst <= 0 || src == dst) return false;
        Road r = new Road(name, src, dst, dist, cap, type, status);
        return roadDAO.insert(r);
    }

    public boolean updateRoad(int id, String name, int src, int dst, double dist, int cap, String type, String status) {
        if (id <= 0 || src <= 0 || dst <= 0) return false;
        Road r = new Road(id, name, src, dst, dist, cap, type, status);
        return roadDAO.update(r);
    }

    public boolean toggleRoadStatus(int id, String newStatus) {
        return roadDAO.updateStatus(id, newStatus);
    }

    public boolean deleteRoad(int id) {
        return roadDAO.delete(id);
    }
}
