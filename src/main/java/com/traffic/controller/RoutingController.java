package com.traffic.controller;

import com.traffic.service.RoutingService;
import com.traffic.service.RoutingService.RouteResult;

/**
 * Controller mediating between Swing UI (Routing / Emergency / Map) and RoutingService Dijkstra engine.
 */
public class RoutingController {

    private final RoutingService routingService = new RoutingService();

    public RouteResult findRoute(int sourceJunctionId, int destinationJunctionId, boolean isEmergency) {
        return routingService.calculate(sourceJunctionId, destinationJunctionId, isEmergency);
    }
}
