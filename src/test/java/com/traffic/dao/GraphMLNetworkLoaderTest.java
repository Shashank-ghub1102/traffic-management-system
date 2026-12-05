package com.traffic.dao;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.traffic.model.Junction;
import com.traffic.model.Road;

class GraphMLNetworkLoaderTest {

    @Test
    void graphmlRoadNetworkShouldLoadPotheriAreaData() {
        List<Junction> junctions = GraphMLRoadLoader.loadJunctions();
        List<Road> roads = GraphMLRoadLoader.loadRoads();

        assertFalse(junctions.isEmpty(), "GraphML should contain at least one local Potheri junction");
        assertFalse(roads.isEmpty(), "GraphML should contain at least one local Potheri road");
        assertTrue(junctions.size() > 20, "Potheri locality should include multiple nearby junctions");
        assertTrue(roads.size() > 20, "Potheri locality should include multiple nearby road segments");
        for (Junction junction : junctions) {
            assertTrue(junction.getLatitude() >= GraphMLRoadLoader.MIN_LAT
                && junction.getLatitude() <= GraphMLRoadLoader.MAX_LAT,
                "Junction outside the strict Potheri latitude range");
            assertTrue(junction.getLongitude() >= GraphMLRoadLoader.MIN_LON
                && junction.getLongitude() <= GraphMLRoadLoader.MAX_LON,
                "Junction outside the strict Potheri longitude range");
        }

        assertTrue(junctions.stream().noneMatch(j -> j.getName().contains("Sector Jct")));
        assertTrue(junctions.stream().noneMatch(j -> j.getName().contains("Main Arch Gate")));
    }
}
