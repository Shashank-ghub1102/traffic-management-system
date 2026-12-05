package com.traffic.service;

import com.traffic.dao.RoadDAO;
import com.traffic.model.Road;

import java.util.*;

/**
 * Dijkstra's shortest-path routing service operating over the MySQL road graph.
 * Fetches open roads from RoadDAO and computes time-weighted shortest paths.
 */
public class RoutingService {

    private final RoadDAO roadDAO = new RoadDAO();

    /** Result object returned for every route calculation. */
    public static class RouteResult {
        public boolean found = false;
        public List<Integer> junctionPath   = new ArrayList<>();
        public List<String>  junctionNames  = new ArrayList<>();
        public List<Road>    roadPath       = new ArrayList<>();
        public double        totalDistanceKm = 0.0;
        public double        estimatedMinutes = 0.0;
        public String        pathSummary    = "";
    }

    /**
     * Calculates the fastest route (minimum travel-time) from source to destination
     * using Dijkstra's algorithm over all OPEN roads in the MySQL database.
     *
     * @param sourceId      origin junction ID
     * @param destinationId destination junction ID
     * @param isEmergency   true = emergency weight reduction (ignores 30% of congestion)
     * @return RouteResult with path and statistics
     */
    public RouteResult calculate(int sourceId, int destinationId, boolean isEmergency) {
        RouteResult result = new RouteResult();
        if (sourceId == destinationId) {
            result.found = true;
            result.junctionPath.add(sourceId);
            result.pathSummary = "Already at destination.";
            return result;
        }

        // Build adjacency map from all open roads
        List<Road> allOpenRoads = roadDAO.getAll().stream()
                .filter(r -> "OPEN".equalsIgnoreCase(r.getStatus()))
                .toList();

        Map<Integer, List<Road>> adj = new HashMap<>();
        for (Road road : allOpenRoads) {
            adj.computeIfAbsent(road.getSourceJunction(), k -> new ArrayList<>()).add(road);
        }

        // Dijkstra: cost = estimated travel time in minutes
        Map<Integer, Double> dist   = new HashMap<>();
        Map<Integer, Integer> prev  = new HashMap<>();
        Map<Integer, Road>   prevRd = new HashMap<>();
        PriorityQueue<int[]> pq    = new PriorityQueue<>(Comparator.comparingDouble(a -> dist.getOrDefault(a[0], Double.MAX_VALUE)));

        // Collect all junction IDs
        Set<Integer> allJunctions = new HashSet<>();
        for (Road r : allOpenRoads) {
            allJunctions.add(r.getSourceJunction());
            allJunctions.add(r.getDestinationJunction());
        }
        for (int jId : allJunctions) dist.put(jId, Double.MAX_VALUE);
        dist.put(sourceId, 0.0);
        pq.offer(new int[]{sourceId});

        while (!pq.isEmpty()) {
            int current = pq.poll()[0];
            if (current == destinationId) break;

            for (Road road : adj.getOrDefault(current, Collections.emptyList())) {
                int neighbor = road.getDestinationJunction();
                // Speed in km/h: primary=80, secondary=60, residential=40, tertiary=50
                double speedKmh = speedForType(road.getRoadType(), isEmergency);
                double timeMin  = (road.getDistance() / speedKmh) * 60.0;
                double newCost  = dist.getOrDefault(current, Double.MAX_VALUE) + timeMin;

                if (newCost < dist.getOrDefault(neighbor, Double.MAX_VALUE)) {
                    dist.put(neighbor, newCost);
                    prev.put(neighbor, current);
                    prevRd.put(neighbor, road);
                    pq.offer(new int[]{neighbor});
                }
            }
        }

        if (dist.getOrDefault(destinationId, Double.MAX_VALUE) == Double.MAX_VALUE) {
            result.found      = false;
            result.pathSummary = "No navigable path found. Some roads may be CLOSED.";
            return result;
        }

        // Reconstruct path
        LinkedList<Integer> path    = new LinkedList<>();
        LinkedList<Road>    pathRds = new LinkedList<>();
        int curr = destinationId;
        while (prev.containsKey(curr)) {
            path.addFirst(curr);
            pathRds.addFirst(prevRd.get(curr));
            result.totalDistanceKm += prevRd.get(curr).getDistance();
            curr = prev.get(curr);
        }
        path.addFirst(sourceId);

        result.found          = true;
        result.junctionPath   = new ArrayList<>(path);
        result.roadPath       = new ArrayList<>(pathRds);
        result.estimatedMinutes = Math.round(dist.get(destinationId) * 10.0) / 10.0;
        result.totalDistanceKm  = Math.round(result.totalDistanceKm * 100.0) / 100.0;

        // Build human-readable summary (junction names must be set by caller if needed)
        result.pathSummary = "Route: " + path.size() + " junctions, "
                + result.totalDistanceKm + " km, ~" + result.estimatedMinutes + " min";

        return result;
    }

    private double speedForType(String roadType, boolean isEmergency) {
        double base = switch (roadType == null ? "" : roadType.toLowerCase()) {
            case "primary"      -> 80.0;
            case "secondary"    -> 60.0;
            case "tertiary"     -> 50.0;
            case "residential"  -> 40.0;
            default             -> 50.0;
        };
        return isEmergency ? base * 1.3 : base;   // emergency gets 30% speed bonus
    }
}
