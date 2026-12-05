package com.traffic.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.traffic.model.Vehicle;
import com.traffic.service.RoutingService.RouteResult;

/**
 * Computes a before/after comparison when a road is closed, mirroring the
 * SIH Python prototype's {@code compare_scenarios()}: for every active
 * vehicle, recompute its route after the closure and report which vehicles
 * were affected, their new distance/time, and the fleet-wide totals.
 *
 * Usage: call {@link #snapshotRoutes} BEFORE closing the road (so the
 * baseline reflects the road still being OPEN), then close the road, then
 * call {@link #compare} to get the impact.
 */
public class ClosureImpactService {

    private final RoutingService routing = new RoutingService();

    /** Baseline routes for every vehicle with a valid source/destination, keyed by vehicle id. */
    public Map<Integer, RouteResult> snapshotRoutes(List<Vehicle> vehicles) {
        Map<Integer, RouteResult> snapshot = new LinkedHashMap<>();
        for (Vehicle v : vehicles) {
            if (v.getSourceJunction() > 0 && v.getDestinationJunction() > 0
                    && v.getSourceJunction() != v.getDestinationJunction()) {
                snapshot.put(v.getVehicleId(), routing.calculate(v.getSourceJunction(), v.getDestinationJunction(), false));
            }
        }
        return snapshot;
    }

    /** Recomputes routes after the closure and compares them against the snapshot. */
    public ComparisonResult compare(List<Vehicle> vehicles, Map<Integer, RouteResult> before,
                                     int closedRoadSource, int closedRoadDestination) {
        ComparisonResult result = new ComparisonResult();

        for (Vehicle v : vehicles) {
            RouteResult b = before.get(v.getVehicleId());
            if (b == null) {
                continue;
            }
            RouteResult a = routing.calculate(v.getSourceJunction(), v.getDestinationJunction(), false);

            boolean usedClosedRoad = usesEdge(b, closedRoadSource, closedRoadDestination);
            boolean pathChanged = !b.junctionPath.equals(a.junctionPath);

            if (b.found) {
                result.totalBaseKm += b.totalDistanceKm;
                result.totalBaseMin += b.estimatedMinutes;
            }
            if (a.found) {
                result.totalNewKm += a.totalDistanceKm;
                result.totalNewMin += a.estimatedMinutes;
            }

            if (usedClosedRoad || pathChanged) {
                VehicleImpact vi = new VehicleImpact();
                vi.vehicleId = v.getVehicleId();
                vi.vehicleType = v.getType();
                vi.usedClosedRoad = usedClosedRoad;
                vi.beforeFound = b.found;
                vi.afterFound = a.found;
                vi.baseDistanceKm = b.totalDistanceKm;
                vi.newDistanceKm = a.totalDistanceKm;
                vi.baseMinutes = b.estimatedMinutes;
                vi.newMinutes = a.estimatedMinutes;
                result.impacts.add(vi);
            }
        }

        result.affectedCount = result.impacts.size();
        return result;
    }

    private boolean usesEdge(RouteResult r, int a, int b) {
        List<Integer> path = r.junctionPath;
        for (int i = 0; i < path.size() - 1; i++) {
            int u = path.get(i);
            int v = path.get(i + 1);
            if ((u == a && v == b) || (u == b && v == a)) {
                return true;
            }
        }
        return false;
    }

    public static class VehicleImpact {
        public int vehicleId;
        public String vehicleType;
        public boolean usedClosedRoad;
        public boolean beforeFound;
        public boolean afterFound;
        public double baseDistanceKm;
        public double newDistanceKm;
        public double baseMinutes;
        public double newMinutes;
    }

    public static class ComparisonResult {
        public final List<VehicleImpact> impacts = new ArrayList<>();
        public int affectedCount;
        public double totalBaseKm;
        public double totalNewKm;
        public double totalBaseMin;
        public double totalNewMin;
    }
}
