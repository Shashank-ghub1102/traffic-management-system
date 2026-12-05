package com.traffic.controller;

import com.traffic.dao.SignalDAO;
import com.traffic.model.TrafficSignal;

import java.util.List;

/**
 * Controller mediating between Swing UI and SignalDAO.
 */
public class SignalController {

    private final SignalDAO signalDAO = new SignalDAO();

    public List<TrafficSignal> getAllSignals() {
        return signalDAO.getAll();
    }

    public TrafficSignal getSignalByJunction(int junctionId) {
        return signalDAO.getByJunction(junctionId);
    }

    public boolean updateSignal(int id, int red, int yellow, int green, String state, boolean override) {
        TrafficSignal s = new TrafficSignal(id, 0, red, yellow, green, state, override);
        return signalDAO.update(s);
    }

    public boolean manualOverride(int junctionId, String state) {
        return signalDAO.setState(junctionId, state, true);
    }

    public boolean resetOverride(int junctionId) {
        return signalDAO.setState(junctionId, "RED", false);
    }
}
