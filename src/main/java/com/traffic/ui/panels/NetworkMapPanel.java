package com.traffic.ui.panels;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import com.traffic.controller.EmergencyController;
import com.traffic.controller.IncidentController;
import com.traffic.controller.JunctionController;
import com.traffic.controller.RoadController;
import com.traffic.controller.SignalController;
import com.traffic.controller.SimulationController;
import com.traffic.controller.VehicleController;
import com.traffic.dao.GraphMLRoadLoader;
import com.traffic.model.EmergencyVehicle;
import com.traffic.model.Incident;
import com.traffic.model.Junction;
import com.traffic.model.Road;
import com.traffic.model.TrafficSignal;
import com.traffic.model.Vehicle;
import com.traffic.service.TrafficSimulationService;
import com.traffic.ui.UITheme;

/**
 * 2D Interactive Map Canvas visualizing OpenStreetMap road network nodes, edges,
 * traffic signals, live moving vehicles, and emergency corridors.
 */
public class NetworkMapPanel extends JPanel implements TrafficSimulationService.SimulationListener {

    private final JunctionController  junctionCtrl  = new JunctionController();
    private final RoadController      roadCtrl      = new RoadController();
    private final VehicleController   vehicleCtrl   = new VehicleController();
    private final SignalController    signalCtrl    = new SignalController();
    private final IncidentController  incidentCtrl  = new IncidentController();
    private final EmergencyController emergencyCtrl = new EmergencyController();

    private final SimulationController simulationCtrl;
    private final Timer animationTimer;

    private final MapCanvas canvas = new MapCanvas();
    private final JLabel lblStatus = new JLabel("Simulation: IDLE");

    public NetworkMapPanel(TrafficSimulationService simulationService) {
        this.simulationCtrl = new SimulationController(simulationService);
        this.simulationCtrl.addListener(this);
        this.animationTimer = new Timer(50, e -> canvas.repaint());

        setLayout(new BorderLayout());
        setBackground(UITheme.BG_DARK);

        // Control Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(UITheme.BG_CARD);

        JButton btnStart = UITheme.createSuccessButton("Start Simulation");
        btnStart.addActionListener(e -> {
            simulationCtrl.startSimulation();
            animationTimer.start();
            lblStatus.setText("Simulation: RUNNING (Live Tick)");
            canvas.repaint();
        });

        JButton btnPause = UITheme.createSecondaryButton("Pause");
        btnPause.addActionListener(e -> {
            simulationCtrl.pauseSimulation();
            animationTimer.stop();
            lblStatus.setText("Simulation: PAUSED");
        });

        JButton btnReset = UITheme.createDangerButton("Reset");
        btnReset.addActionListener(e -> {
            simulationCtrl.resetSimulation();
            animationTimer.stop();
            lblStatus.setText("Simulation: RESET");
            canvas.repaint();
        });

        JButton btnRefresh = UITheme.createPrimaryButton("Refresh Map");
        btnRefresh.addActionListener(e -> canvas.repaint());

        lblStatus.setFont(UITheme.FONT_BOLD);
        lblStatus.setForeground(UITheme.TEXT_SECONDARY);
        lblStatus.setBorder(new EmptyBorder(0, 15, 0, 0));

        toolbar.add(btnStart);
        toolbar.add(btnPause);
        toolbar.add(btnReset);
        toolbar.add(btnRefresh);
        toolbar.add(lblStatus);

        add(toolbar, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
    }

    @Override
    public void onTick(String logMessage) {
        SwingUtilities.invokeLater(() -> {
            lblStatus.setText(logMessage);
            canvas.repaint();
        });
    }

    public void refreshMap() {
        canvas.repaint();
    }

    /**
     * Custom Canvas that projects GPS coordinates onto 2D panel space.
     */
    private class MapCanvas extends JPanel {

        public MapCanvas() {
            setBackground(new Color(13, 17, 27));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            List<Junction> junctions = junctionCtrl.getAllJunctions();
            List<Road> roads = roadCtrl.getAllRoads();
            List<Vehicle> vehicles = vehicleCtrl.getAllVehicles();
            List<TrafficSignal> signals = signalCtrl.getAllSignals();
            List<Incident> incidents = incidentCtrl.getActiveIncidents();
            List<EmergencyVehicle> emergencies = emergencyCtrl.getActiveEmergencyVehicles();

            if (junctions.isEmpty()) {
                g2.setColor(UITheme.TEXT_MUTED);
                g2.setFont(UITheme.FONT_HEADER);
                g2.drawString("No network data loaded from MySQL database. Please verify schema & seed.", 40, 50);
                return;
            }

            double minLat = GraphMLRoadLoader.MIN_LAT;
            double maxLat = GraphMLRoadLoader.MAX_LAT;
            double minLon = GraphMLRoadLoader.MIN_LON;
            double maxLon = GraphMLRoadLoader.MAX_LON;
            double longitudeScale = Math.cos(Math.toRadians((minLat + maxLat) / 2.0));
            double geographicWidth = (maxLon - minLon) * longitudeScale;
            double geographicHeight = maxLat - minLat;
            int pad = 30;
            double scale = Math.min((getWidth() - 2.0 * pad) / geographicWidth,
                    (getHeight() - 2.0 * pad) / geographicHeight);
            double left = (getWidth() - geographicWidth * scale) / 2.0;
            double top = (getHeight() - geographicHeight * scale) / 2.0;

            Map<Integer, Point> jPos = new HashMap<>();
            Map<Integer, Junction> junctionById = new HashMap<>();
            for (Junction j : junctions) {
                // Longitude -> X, Latitude -> Y (inverted because lat increases north)
                int x = (int) Math.round(left + (j.getLongitude() - minLon) * longitudeScale * scale);
                int y = (int) Math.round(top + (maxLat - j.getLatitude()) * scale);
                jPos.put(j.getJunctionId(), new Point(x, y));
                junctionById.put(j.getJunctionId(), j);
            }

            // 1. Draw Road Edges — follow the real OSM way geometry where we have it,
            //    so curved roads render as their actual shape instead of a straight
            //    line between the two endpoint junctions.
            for (Road r : roads) {
                List<Point> pathPoints = new ArrayList<>();
                if (r.hasDetailedGeometry()) {
                    for (double[] pt : r.getGeometry()) {
                        int x = (int) Math.round(left + (pt[1] - minLon) * longitudeScale * scale);
                        int y = (int) Math.round(top + (maxLat - pt[0]) * scale);
                        pathPoints.add(new Point(x, y));
                    }
                } else {
                    Point p1 = jPos.get(r.getSourceJunction());
                    Point p2 = jPos.get(r.getDestinationJunction());
                    if (p1 != null) pathPoints.add(p1);
                    if (p2 != null) pathPoints.add(p2);
                }

                if (pathPoints.size() < 2) continue;

                if ("CLOSED".equalsIgnoreCase(r.getStatus())) {
                    g2.setColor(UITheme.ACCENT_RED);
                    g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{6.0f, 6.0f}, 0.0f));
                } else {
                    g2.setColor(new Color(75, 85, 110));
                    g2.setStroke(new BasicStroke(2.0f));
                }
                for (int i = 0; i < pathPoints.size() - 1; i++) {
                    Point a = pathPoints.get(i);
                    Point b = pathPoints.get(i + 1);
                    g2.draw(new Line2D.Double(a.x, a.y, b.x, b.y));
                }
            }

            // Reset Stroke
            g2.setStroke(new BasicStroke(1.0f));

            // 2. Map Signals to Junctions
            Map<Integer, String> sigStates = new HashMap<>();
            for (TrafficSignal s : signals) {
                sigStates.put(s.getJunctionId(), s.getCurrentState());
            }

            // 3. Draw Junction Nodes & Signals
            for (Junction j : junctions) {
                Point p = jPos.get(j.getJunctionId());
                if (p == null) continue;

                // Compact junction dot
                g2.setColor(UITheme.ACCENT_BLUE);
                g2.fill(new Ellipse2D.Double((double) p.x - 3, (double) p.y - 3, 6, 6));

                // Only signalized junctions get a signal-status dot.
                String state = sigStates.get(j.getJunctionId());
                if (state != null) {
                    if ("GREEN".equalsIgnoreCase(state)) g2.setColor(UITheme.ACCENT_GREEN);
                    else if ("YELLOW".equalsIgnoreCase(state)) g2.setColor(UITheme.ACCENT_YELLOW);
                    else g2.setColor(UITheme.ACCENT_RED);
                    g2.fill(new Ellipse2D.Double((double) p.x + 8, (double) p.y - 12, 8, 8));
                }

            }

            // 4. Draw Incidents
            for (Incident inc : incidents) {
                for (Road r : roads) {
                    if (r.getRoadId() == inc.getRoadId()) {
                        Point p1 = jPos.get(r.getSourceJunction());
                        Point p2 = jPos.get(r.getDestinationJunction());
                        if (p1 != null && p2 != null) {
                            int midX = (p1.x + p2.x) / 2;
                            int midY = (p1.y + p2.y) / 2;
                            g2.setColor(UITheme.ACCENT_YELLOW);
                            g2.setFont(UITheme.FONT_BOLD);
                            g2.drawString("INCIDENT: " + inc.getType(), midX - 10, midY - 6);
                        }
                    }
                }
            }

            // 5. Draw Vehicles
            Map<Integer, TrafficSimulationService.VehicleMotion> vehicleMotions = simulationCtrl.getVehicleMotions();
            for (Vehicle v : vehicles) {
                Point p = jPos.get(v.getCurrentJunction());
                TrafficSimulationService.VehicleMotion motion = vehicleMotions.get(v.getVehicleId());
                if (motion != null) {
                    Point from = jPos.get(motion.fromJunction());
                    Point to = jPos.get(motion.toJunction());
                    if (from != null && to != null) {
                        p = new Point(
                                (int) (from.x + (to.x - from.x) * motion.progress()),
                                (int) (from.y + (to.y - from.y) * motion.progress()));
                    }
                }
                if (p != null) {
                    g2.setColor(UITheme.ACCENT_CYAN);
                    g2.fill(new Ellipse2D.Double((double) p.x - 4, (double) p.y - 4, 8, 8));
                }
            }

            // 6. Draw Emergency Vehicles
            for (EmergencyVehicle ev : emergencies) {
                Point p = jPos.get(ev.getCurrentJunction());
                if (p != null) {
                    g2.setColor(UITheme.ACCENT_RED);
                    g2.fill(new Ellipse2D.Double((double) p.x - 7, (double) p.y - 7, 14, 14));
                    g2.setColor(Color.WHITE);
                    g2.setFont(UITheme.FONT_SMALL);
                    g2.drawString("EMERGENCY", p.x - 12, p.y + 4);
                }
            }

            // 7. Legend
            drawMapTitle(g2);
            drawLegend(g2, junctions.size(), roads.size());
        }

        private void drawMapTitle(Graphics2D g2) {
            g2.setFont(UITheme.FONT_HEADER);
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.drawString("SRM / POTHERI", 20, 28);
            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString("Live road network", 20, 44);
        }

        private void drawLegend(Graphics2D g2, int junctionCount, int roadCount) {
            int lx = 20;
            int ly = getHeight() - 108;
            g2.setColor(new Color(28, 34, 52, 220));
            g2.fillRoundRect(lx, ly, 270, 98, 8, 8);
            g2.setColor(new Color(45, 55, 80));
            g2.drawRoundRect(lx, ly, 270, 98, 8, 8);

            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.drawString("Map Legend:", lx + 10, ly + 18);
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString(junctionCount + " junctions  |  " + roadCount + " roads", lx + 10, ly + 34);

            g2.setColor(UITheme.ACCENT_GREEN);
            g2.fillOval(lx + 10, ly + 44, 8, 8);
            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.drawString("Green Signal", lx + 25, ly + 52);

            g2.setColor(UITheme.ACCENT_RED);
            g2.fillOval(lx + 135, ly + 44, 8, 8);
            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.drawString("Red Signal", lx + 150, ly + 52);

            g2.setColor(UITheme.ACCENT_CYAN);
            g2.fillOval(lx + 10, ly + 66, 8, 8);
            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.drawString("Vehicle", lx + 25, ly + 74);

            g2.setColor(UITheme.ACCENT_RED);
            g2.fillOval(lx + 135, ly + 66, 8, 8);
            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.drawString("Emergency Unit", lx + 150, ly + 74);
        }
    }
}
