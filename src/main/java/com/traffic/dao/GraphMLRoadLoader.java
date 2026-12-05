package com.traffic.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.traffic.model.Junction;
import com.traffic.model.Road;

/**
 * Loads the real OpenStreetMap-derived road network for the SRM / Potheri study
 * area (PIN 603203). Tightly scoped to the core Potheri urban corridor including
 * SRM University Main Campus, Potheri Railway Station, GST Road (NH 45),
 * SRM Hospital, Tech Park, and Estancia.
 */
public final class GraphMLRoadLoader {

    private static final String CLASSPATH_RESOURCE = "/data/potheri_chennai_network.graphml";
    private static final String PATH_OVERRIDE_PROPERTY = "graphml.path";

    // Strictly bounded to the core Potheri & SRM University corridor (PIN 603203).
    // Filters out distant outskirts so the campus network is crisp, zoomed, and cohesive.
    public static final double MIN_LAT = 12.816;
    public static final double MAX_LAT = 12.834;
    public static final double MIN_LON = 80.035;
    public static final double MAX_LON = 80.054;

    private static final Pattern DIGITS = Pattern.compile("\\d+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");
    private static final Logger LOGGER = Logger.getLogger(GraphMLRoadLoader.class.getName());

    private GraphMLRoadLoader() {
    }

    public static List<Junction> loadJunctions() {
        return load().junctions;
    }

    public static List<Road> loadRoads() {
        return load().roads;
    }

    public static GraphNetwork load() {
        try (InputStream in = openGraphMlStream()) {
            if (in == null) {
                LOGGER.warning("Could not find " + CLASSPATH_RESOURCE
                    + " on classpath or via -D" + PATH_OVERRIDE_PROPERTY + ".");
                return new GraphNetwork(new ArrayList<>(), new ArrayList<>());
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            Document document = factory.newDocumentBuilder().parse(in);

            Map<String, Junction> junctionsById = new LinkedHashMap<>();
            Map<String, Integer> syntheticIdMap = new HashMap<>();
            NodeList nodeList = document.getElementsByTagName("node");
            int nextSyntheticId = 1;

            for (int i = 0; i < nodeList.getLength(); i++) {
                Element node = (Element) nodeList.item(i);
                String id = node.getAttribute("id");
                if (id == null || id.trim().isEmpty()) {
                    continue;
                }

                String latitude = getDataValue(node, "d4");
                String longitude = getDataValue(node, "d5");
                if (latitude == null || longitude == null) {
                    continue;
                }

                double lat = Double.parseDouble(latitude.trim());
                double lon = Double.parseDouble(longitude.trim());
                if (lat < MIN_LAT || lat > MAX_LAT || lon < MIN_LON || lon > MAX_LON) {
                    continue;
                }

                long osmNodeId = parseFirstLong(id);
                int syntheticId = nextSyntheticId++;

                Junction junction = new Junction(syntheticId, "Junction " + osmNodeId, lat, lon, null);
                junction.setOsmNodeId(osmNodeId);
                junctionsById.put(id, junction);
                syntheticIdMap.put(id, syntheticId);
            }

            List<Road> roads = new ArrayList<>();
            NodeList edgeList = document.getElementsByTagName("edge");
            for (int i = 0; i < edgeList.getLength(); i++) {
                Element edge = (Element) edgeList.item(i);
                String source = edge.getAttribute("source");
                String target = edge.getAttribute("target");
                if (source == null || target == null) {
                    continue;
                }

                if (!junctionsById.containsKey(source) || !junctionsById.containsKey(target)) {
                    continue;
                }

                Junction src = junctionsById.get(source);
                Junction dst = junctionsById.get(target);

                String roadName = getDataValue(edge, "d15");
                String highwayType = getDataValue(edge, "d9");
                String normType = normalizeType(highwayType);

                if (roadName == null || roadName.isBlank()) roadName = "Unnamed Road";

                String osmIdRaw = getDataValue(edge, "d8");
                long osmWayId = parseFirstLong(osmIdRaw);

                List<double[]> geometry = parseGeometry(getDataValue(edge, "d13"));

                double distance = geometry.size() >= 2
                        ? geometryLengthKm(geometry)
                        : haversineKm(src.getLatitude(), src.getLongitude(), dst.getLatitude(), dst.getLongitude());

                int capacity = "primary".equals(normType) ? 2400 : ("secondary".equals(normType) ? 1400 : 800);

                Road road = new Road(i + 1, roadName, syntheticIdMap.get(source), syntheticIdMap.get(target),
                        distance, capacity, normType, "OPEN");
                road.setSourceName(src.getName());
                road.setDestinationName(dst.getName());
                road.setOsmWayId(osmWayId);
                road.setGeometry(geometry);
                roads.add(road);
            }

            return new GraphNetwork(new ArrayList<>(junctionsById.values()), roads);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Unable to load the GraphML network", ex);
            return new GraphNetwork(new ArrayList<>(), new ArrayList<>());
        }
    }

    private static InputStream openGraphMlStream() throws IOException {
        String override = System.getProperty(PATH_OVERRIDE_PROPERTY);
        if (override != null && !override.isBlank()) {
            Path path = Paths.get(override);
            if (Files.exists(path)) {
                return Files.newInputStream(path);
            }
            LOGGER.warning("-D" + PATH_OVERRIDE_PROPERTY + "=" + override
                + " does not exist; using bundled dataset.");
        }
        return GraphMLRoadLoader.class.getResourceAsStream(CLASSPATH_RESOURCE);
    }

    private static String getDataValue(Element parent, String keyName) {
        NodeList dataNodes = parent.getElementsByTagName("data");
        for (int i = 0; i < dataNodes.getLength(); i++) {
            Element data = (Element) dataNodes.item(i);
            String key = data.getAttribute("key");
            if (key != null && key.equals(keyName)) {
                String value = data.getTextContent();
                if (value != null && !value.trim().isEmpty()) {
                    return value.trim();
                }
            }
        }
        return null;
    }

    private static String normalizeType(String highwayType) {
        if (highwayType == null) {
            return "residential";
        }
        String normalized = highwayType.trim().toLowerCase(Locale.ROOT);
        if (normalized.contains("motorway") || normalized.contains("trunk") || normalized.contains("primary")) {
            return "primary";
        }
        if (normalized.contains("secondary")) {
            return "secondary";
        }
        if (normalized.contains("tertiary")) {
            return "tertiary";
        }
        return "residential";
    }

    private static List<double[]> parseGeometry(String wkt) {
        List<double[]> points = new ArrayList<>();
        if (wkt == null) {
            return points;
        }
        String trimmed = wkt.trim();
        int start = trimmed.indexOf('(');
        int end = trimmed.lastIndexOf(')');
        if (start < 0 || end < 0 || end <= start) {
            return points;
        }
        String inner = trimmed.substring(start + 1, end);
        for (String pair : inner.split(",")) {
            String[] parts = WHITESPACE.split(pair.trim());
            if (parts.length >= 2) {
                try {
                    double lon = Double.parseDouble(parts[0]);
                    double lat = Double.parseDouble(parts[1]);
                    points.add(new double[]{lat, lon});
                } catch (NumberFormatException ignored) {}
            }
        }
        return points;
    }

    private static long parseFirstLong(String raw) {
        if (raw == null) {
            return 0L;
        }
        Matcher m = DIGITS.matcher(raw);
        if (m.find()) {
            try {
                return Long.parseLong(m.group());
            } catch (NumberFormatException ignored) {}
        }
        return 0L;
    }

    private static double geometryLengthKm(List<double[]> points) {
        double totalKm = 0.0;
        for (int i = 0; i < points.size() - 1; i++) {
            double[] a = points.get(i);
            double[] b = points.get(i + 1);
            totalKm += haversineKm(a[0], a[1], b[0], b[1]);
        }
        return totalKm;
    }

    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadiusKm * c;
    }

    public static final class GraphNetwork {
        public final List<Junction> junctions;
        public final List<Road> roads;

        public GraphNetwork(List<Junction> junctions, List<Road> roads) {
            this.junctions = junctions;
            this.roads = roads;
        }
    }
}
