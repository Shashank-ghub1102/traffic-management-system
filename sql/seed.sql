-- ============================================================
--  SEED DATA  |  Database: smart_traffic
--
--  The road network (junctions, roads, road geometry, traffic
--  signals, and demo vehicles) is now generated from the real
--  OpenStreetMap GraphML export for the SRM/Potheri study area
--  instead of being hand-typed here. Hand-typed coordinates and
--  names cannot reproduce real OSM geometry/connectivity.
--
--  STEP 1: Run this file (schema.sql, then this file) to create
--          the schema and clear any previous data.
--
--  STEP 2: Populate the real network by running the importer:
--
--      mvn compile exec:java -Dexec.mainClass=com.traffic.dao.NetworkImportTool
--
--  That tool reads
--      src/main/resources/data/potheri_chennai_network.graphml
--  (a real OSM extract around SRM Institute of Science and
--  Technology, Potheri) via GraphMLRoadLoader, and writes real
--  junctions, roads, road geometry, traffic signals, and a
--  handful of demo vehicles into MySQL.
-- ============================================================

USE smart_traffic;

SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM emergency_vehicles;
DELETE FROM incidents;
DELETE FROM traffic_signals;
DELETE FROM vehicles;
DELETE FROM road_geometry;
DELETE FROM roads;
DELETE FROM junctions;

SET FOREIGN_KEY_CHECKS = 1;
