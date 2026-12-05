package com.traffic.controller;

import java.util.Map;

import com.traffic.service.TrafficSimulationService;

/**
 * Controller mediating between Swing Simulation Panel and TrafficSimulationService engine.
 */
public class SimulationController {

    private final TrafficSimulationService simulationService;

    public SimulationController(TrafficSimulationService service) {
        this.simulationService = service;
    }

    public void startSimulation() {
        simulationService.activateAllVehicles();
        simulationService.start();
    }

    public void pauseSimulation() {
        simulationService.pause();
    }

    public void resetSimulation() {
        simulationService.pause();
        simulationService.resetAllVehicles();
    }

    public boolean isRunning() {
        return simulationService.isRunning();
    }

    public Map<Integer, TrafficSimulationService.VehicleMotion> getVehicleMotions() {
        return simulationService.getVehicleMotions();
    }

    public void addListener(TrafficSimulationService.SimulationListener listener) {
        simulationService.addListener(listener);
    }
}
