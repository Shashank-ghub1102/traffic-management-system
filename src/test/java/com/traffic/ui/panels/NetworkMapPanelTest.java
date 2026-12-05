package com.traffic.ui.panels;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.traffic.dao.GraphMLRoadLoader;
import com.traffic.model.Junction;
import com.traffic.model.Road;

class NetworkMapPanelTest {

    @Test
    void potheriGraphmlNetworkShouldLoadRoadGraph() {
        List<Junction> junctions = GraphMLRoadLoader.loadJunctions();
        List<Road> roads = GraphMLRoadLoader.loadRoads();

        assertFalse(junctions.isEmpty());
        assertFalse(roads.isEmpty());
        assertTrue(junctions.size() > 20);
        assertTrue(roads.size() > 20);

        for (Junction junction : junctions) {
            assertTrue(junction.getLatitude() >= 12.70 && junction.getLatitude() <= 12.90);
            assertTrue(junction.getLongitude() >= 79.95 && junction.getLongitude() <= 80.15);
        }
    }
}
