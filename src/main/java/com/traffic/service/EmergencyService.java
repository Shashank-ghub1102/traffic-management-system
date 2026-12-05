package com.traffic.service;

import com.traffic.dao.EmergencyDAO;
import com.traffic.dao.SignalDAO;
import com.traffic.model.EmergencyVehicle;

import java.util.List;

/**
 * Service handling Emergency Vehicle routing, dispatch, green corridors, and status lifecycle.
 */
public class EmergencyService {

    private final EmergencyDAO emergencyDAO;
    private final RoutingService routingService;
    private final SignalDAO signalDAO;

    public EmergencyService() {
        this.emergencyDAO = new EmergencyDAO();
        this.routingService = new RoutingService();
        this.signalDAO = new SignalDAO();
    }

    public List<EmergencyVehicle> getAll() {
        return emergencyDAO.getAll();
    }

    public List<EmergencyVehicle> getActive() {
        return emergencyDAO.getActive();
    }

    public boolean dispatchVehicle(EmergencyVehicle ev) {
        if (ev == null) return false;

        // Compute optimal emergency route
        RoutingService.RouteResult route = routingService.calculate(
                ev.getCurrentJunction(),
                ev.getDestinationJunction(),
                true
        );

        if (route.found) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < route.junctionPath.size(); i++) {
                sb.append(route.junctionPath.get(i));
                if (i < route.junctionPath.size() - 1) sb.append(" -> ");
            }
            ev.setRoutePath(sb.toString());

            // Green Wave: Set all signals along this route to GREEN
            for (int jId : route.junctionPath) {
                signalDAO.setState(jId, "GREEN", true);
            }
        } else {
            ev.setRoutePath("Direct Route (No road network path)");
        }

        return emergencyDAO.insert(ev);
    }

    public boolean updateStatus(int emergencyId, String status) {
        return emergencyDAO.updateStatus(emergencyId, status);
    }

    public boolean deleteVehicle(int emergencyId) {
        return emergencyDAO.delete(emergencyId);
    }

    public int getActiveCount() {
        return emergencyDAO.countActive();
    }
}
