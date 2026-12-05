package com.traffic.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.Timer;

import com.traffic.dao.RoadDAO;
import com.traffic.dao.VehicleDAO;
import com.traffic.model.Vehicle;
import com.traffic.service.RoutingService.RouteResult;

/**
 * Background traffic simulation engine.
 *
 * Each tick (every 2 seconds):
 * 1. Moves MOVING vehicles one step along their Dijkstra route.
 * 2. Marks vehicles ARRIVED when they reach destination.
 * 3. Notifies registered SimulationListeners so the UI can refresh.
 */
public class TrafficSimulationService {

    public record VehicleMotion(int fromJunction, int toJunction, double progress) {}

    public interface SimulationListener {
        void onTick(String logMessage);
    }

    private final VehicleDAO    vehicleDAO    = new VehicleDAO();
    private final RoadDAO       roadDAO       = new RoadDAO();
    private final RoutingService routing      = new RoutingService();
    private final List<SimulationListener> listeners = new CopyOnWriteArrayList<>();

    private Timer   timer;
    private boolean running = false;
    private int     tickCount = 0;

    // Computed routes in memory: vehicleId → ordered junction IDs
    private final java.util.Map<Integer, List<Integer>> vehicleRoutes = new java.util.HashMap<>();
    private final Map<Integer, VehicleMotion> vehicleMotions = new HashMap<>();

    public TrafficSimulationService() {
        timer = new Timer(100, e -> tick());
    }

    public void addListener(SimulationListener l) { listeners.add(l); }
    public void removeListener(SimulationListener l) { listeners.remove(l); }

    public synchronized void start() {
        if (!running) { running = true; timer.start(); }
    }

    public synchronized void pause() {
        if (running) { running = false; timer.stop(); }
    }

    public boolean isRunning() { return running; }

    /** Activates all IDLE vehicles by setting them to MOVING and computing routes. */
    public void activateAllVehicles() {
        List<Vehicle> vehicles = vehicleDAO.getAll();
        for (Vehicle v : vehicles) {
            if ("IDLE".equalsIgnoreCase(v.getStatus())) {
                RouteResult route = routing.calculate(
                        v.getSourceJunction(), v.getDestinationJunction(), false);
                if (route.found && route.junctionPath.size() > 1) {
                    vehicleRoutes.put(v.getVehicleId(), route.junctionPath);
                    vehicleMotions.put(v.getVehicleId(), new VehicleMotion(
                            route.junctionPath.get(0), route.junctionPath.get(1), 0.0));
                    vehicleDAO.updateCurrentJunction(v.getVehicleId(), v.getSourceJunction(), "MOVING");
                }
            }
        }
    }

    public void resetAllVehicles() {
        List<Vehicle> vehicles = vehicleDAO.getAll();
        for (Vehicle v : vehicles) {
            vehicleDAO.updateCurrentJunction(v.getVehicleId(), v.getSourceJunction(), "IDLE");
        }
        vehicleRoutes.clear();
        vehicleMotions.clear();
    }

    public Map<Integer, VehicleMotion> getVehicleMotions() {
        return Collections.unmodifiableMap(new HashMap<>(vehicleMotions));
    }

    private void tick() {
        tickCount++;
        StringBuilder log = new StringBuilder();
        log.append("[Tick ").append(tickCount).append("] ");

        int moved = 0, arrived = 0;

        for (Vehicle v : vehicleDAO.getAll()) {
            VehicleMotion motion = vehicleMotions.get(v.getVehicleId());
            if (motion == null || !"MOVING".equalsIgnoreCase(v.getStatus())) continue;

            double nextProgress = motion.progress() + 0.05;
            if (nextProgress < 1.0) {
                vehicleMotions.put(v.getVehicleId(), new VehicleMotion(
                        motion.fromJunction(), motion.toJunction(), nextProgress));
                moved++;
                continue;
            }

            List<Integer> route = vehicleRoutes.get(v.getVehicleId());
            int nextIndex = route == null ? -1 : route.indexOf(motion.toJunction()) + 1;
            if (route == null || nextIndex < 0 || nextIndex >= route.size()) {
                vehicleDAO.updateCurrentJunction(v.getVehicleId(), motion.toJunction(), "ARRIVED");
                vehicleRoutes.remove(v.getVehicleId());
                vehicleMotions.remove(v.getVehicleId());
                arrived++;
            } else {
                int nextJunction = route.get(nextIndex);
                vehicleDAO.updateCurrentJunction(v.getVehicleId(), motion.toJunction(), "MOVING");
                vehicleMotions.put(v.getVehicleId(), new VehicleMotion(
                        motion.toJunction(), nextJunction, 0.0));
                moved++;
            }
        }

        log.append("Vehicles moved: ").append(moved)
           .append(" | Arrived: ").append(arrived);

        String msg = log.toString();
        for (SimulationListener l : listeners) {
            try { l.onTick(msg); } catch (Exception ignored) {}
        }
    }
}
