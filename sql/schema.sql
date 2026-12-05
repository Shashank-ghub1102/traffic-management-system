-- ============================================================
--  Smart Traffic Management & Emergency Response System
--  MySQL Schema  |  Database: smart_traffic
--  Road network area: Potheri, Chennai (PIN 603203)
--  Run this file first, then seed.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS smart_traffic
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_traffic;

-- ── 1. Junctions ────────────────────────────────────────────
-- Represent road-network nodes (intersections / landmarks).
-- Seeded with real OSM nodes from the Potheri area.
CREATE TABLE IF NOT EXISTS junctions (
    junction_id   INT          PRIMARY KEY AUTO_INCREMENT,
    name          VARCHAR(150) NOT NULL,
    latitude      DOUBLE       NOT NULL DEFAULT 0.0,
    longitude     DOUBLE       NOT NULL DEFAULT 0.0,
    location      VARCHAR(255),
    osm_node_id   BIGINT       NULL COMMENT 'Real OpenStreetMap node id, when imported from GraphML',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ── 2. Roads ────────────────────────────────────────────────
-- Directed edges in the traffic graph.
CREATE TABLE IF NOT EXISTS roads (
    road_id              INT          PRIMARY KEY AUTO_INCREMENT,
    road_name            VARCHAR(200),
    source_junction      INT          NOT NULL,
    destination_junction INT          NOT NULL,
    distance             DOUBLE       NOT NULL COMMENT 'kilometres',
    capacity             INT          DEFAULT 200  COMMENT 'vehicles / hour',
    road_type            VARCHAR(60)  DEFAULT 'residential',
    status               VARCHAR(20)  NOT NULL DEFAULT 'OPEN'
                                      COMMENT 'OPEN | CLOSED',
    osm_way_id           BIGINT       NULL COMMENT 'Real OpenStreetMap way id, when imported from GraphML',
    created_at           TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_road_src  FOREIGN KEY (source_junction)
        REFERENCES junctions(junction_id) ON DELETE CASCADE,
    CONSTRAINT fk_road_dst  FOREIGN KEY (destination_junction)
        REFERENCES junctions(junction_id) ON DELETE CASCADE
);

-- ── 2b. Road Geometry ───────────────────────────────────────
-- Ordered intermediate points (OSM way geometry) for each road,
-- so curved OSM roads render as their real shape instead of a
-- single straight line between the two endpoint junctions.
CREATE TABLE IF NOT EXISTS road_geometry (
    geometry_id   INT          PRIMARY KEY AUTO_INCREMENT,
    road_id       INT          NOT NULL,
    seq_order     INT          NOT NULL COMMENT 'Position of this point along the road, 0-based',
    latitude      DOUBLE       NOT NULL,
    longitude     DOUBLE       NOT NULL,

    CONSTRAINT fk_geom_road FOREIGN KEY (road_id)
        REFERENCES roads(road_id) ON DELETE CASCADE
);

-- ── 3. Vehicles ─────────────────────────────────────────────
-- Simulated vehicles traversing the road network.
CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id           INT          PRIMARY KEY AUTO_INCREMENT,
    type                 VARCHAR(30)  NOT NULL  COMMENT 'CAR | BUS | BIKE | TRUCK',
    source_junction      INT,
    destination_junction INT,
    current_junction     INT,
    status               VARCHAR(30)  DEFAULT 'IDLE'
                                      COMMENT 'IDLE | MOVING | ARRIVED | REROUTING',
    created_at           TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_veh_src  FOREIGN KEY (source_junction)
        REFERENCES junctions(junction_id) ON DELETE SET NULL,
    CONSTRAINT fk_veh_dst  FOREIGN KEY (destination_junction)
        REFERENCES junctions(junction_id) ON DELETE SET NULL,
    CONSTRAINT fk_veh_cur  FOREIGN KEY (current_junction)
        REFERENCES junctions(junction_id) ON DELETE SET NULL
);

-- ── 4. Traffic Signals ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS traffic_signals (
    signal_id     INT         PRIMARY KEY AUTO_INCREMENT,
    junction_id   INT         NOT NULL UNIQUE,
    red_time      INT         NOT NULL DEFAULT 30  COMMENT 'seconds',
    yellow_time   INT         NOT NULL DEFAULT 5   COMMENT 'seconds',
    green_time    INT         NOT NULL DEFAULT 25  COMMENT 'seconds',
    current_state VARCHAR(10) NOT NULL DEFAULT 'RED'
                              COMMENT 'RED | YELLOW | GREEN',
    is_override   TINYINT(1)  NOT NULL DEFAULT 0,
    updated_at    TIMESTAMP   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_signal_junc FOREIGN KEY (junction_id)
        REFERENCES junctions(junction_id) ON DELETE CASCADE
);

-- ── 5. Incidents ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS incidents (
    incident_id  INT          PRIMARY KEY AUTO_INCREMENT,
    road_id      INT          NOT NULL,
    type         VARCHAR(40)  NOT NULL  COMMENT 'ACCIDENT | BREAKDOWN | ROAD_BLOCK | CONSTRUCTION',
    severity     VARCHAR(20)  NOT NULL  COMMENT 'LOW | MEDIUM | HIGH | CRITICAL',
    status       VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
                              COMMENT 'ACTIVE | RESOLVED',
    description  TEXT,
    reported_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    resolved_at  TIMESTAMP    NULL,

    CONSTRAINT fk_inc_road FOREIGN KEY (road_id)
        REFERENCES roads(road_id) ON DELETE CASCADE
);

-- ── 6. Emergency Vehicles ───────────────────────────────────
CREATE TABLE IF NOT EXISTS emergency_vehicles (
    emergency_id         INT         PRIMARY KEY AUTO_INCREMENT,
    vehicle_type         VARCHAR(30) NOT NULL  COMMENT 'AMBULANCE | FIRE_TRUCK | POLICE',
    vehicle_number       VARCHAR(30) NOT NULL,
    current_junction     INT,
    destination_junction INT,
    priority             VARCHAR(20) NOT NULL DEFAULT 'HIGH'
                                     COMMENT 'NORMAL | HIGH | CRITICAL',
    status               VARCHAR(30) NOT NULL DEFAULT 'DISPATCHED'
                                     COMMENT 'DISPATCHED | EN_ROUTE | ARRIVED | CANCELLED',
    route_path           TEXT        COMMENT 'Comma-separated junction IDs of Dijkstra path',
    dispatched_at        TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    resolved_at          TIMESTAMP   NULL,

    CONSTRAINT fk_emg_cur FOREIGN KEY (current_junction)
        REFERENCES junctions(junction_id) ON DELETE SET NULL,
    CONSTRAINT fk_emg_dst FOREIGN KEY (destination_junction)
        REFERENCES junctions(junction_id) ON DELETE SET NULL
);

-- ── 7. Reports ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS reports (
    report_id         INT          PRIMARY KEY AUTO_INCREMENT,
    report_type       VARCHAR(60)  NOT NULL  COMMENT 'SIMULATION_SUMMARY | INCIDENT_LOG | TRAFFIC_FLOW',
    total_junctions   INT          DEFAULT 0,
    total_roads       INT          DEFAULT 0,
    active_vehicles   INT          DEFAULT 0,
    congested_roads   INT          DEFAULT 0,
    active_incidents  INT          DEFAULT 0,
    emergency_units   INT          DEFAULT 0,
    notes             TEXT,
    generated_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);
