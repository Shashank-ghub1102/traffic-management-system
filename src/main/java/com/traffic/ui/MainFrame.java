package com.traffic.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import com.traffic.service.TrafficSimulationService;
import com.traffic.ui.panels.DashboardPanel;
import com.traffic.ui.panels.EmergencyPanel;
import com.traffic.ui.panels.IncidentPanel;
import com.traffic.ui.panels.JunctionPanel;
import com.traffic.ui.panels.NetworkMapPanel;
import com.traffic.ui.panels.ReportsPanel;
import com.traffic.ui.panels.RoadPanel;
import com.traffic.ui.panels.RoutingPanel;
import com.traffic.ui.panels.SignalPanel;
import com.traffic.ui.panels.VehiclePanel;

/**
 * Main Application Window containing Navigation Sidebar and Panel CardLayout switcher.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea   = new JPanel(cardLayout);
    private final TrafficSimulationService simulationService = new TrafficSimulationService();

    private final Map<String, JPanel> panels = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    public MainFrame() {
        setTitle("Smart Traffic Management & Emergency Response System (Potheri OSM / MySQL)");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1320, 820);
        setMinimumSize(new Dimension(1050, 700));
        setLocationRelativeTo(null);

        // Root Container
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);

        // 1. Initialize Panels
        DashboardPanel  dashboardPanel  = new DashboardPanel();
        NetworkMapPanel networkMapPanel = new NetworkMapPanel(simulationService);
        RoutingPanel    routingPanel    = new RoutingPanel();
        EmergencyPanel  emergencyPanel  = new EmergencyPanel();
        IncidentPanel   incidentPanel   = new IncidentPanel();
        SignalPanel     signalPanel     = new SignalPanel();
        JunctionPanel   junctionPanel   = new JunctionPanel();
        RoadPanel       roadPanel       = new RoadPanel();
        VehiclePanel    vehiclePanel    = new VehiclePanel();
        ReportsPanel    reportsPanel    = new ReportsPanel();

        panels.put("Dashboard",        dashboardPanel);
        panels.put("Live 2D Map",      networkMapPanel);
        panels.put("Dijkstra Routing", routingPanel);
        panels.put("Emergency Dispatch", emergencyPanel);
        panels.put("Incidents & Hazards", incidentPanel);
        panels.put("Traffic Signals",   signalPanel);
        panels.put("OSM Junctions",    junctionPanel);
        panels.put("Road Segments",    roadPanel);
        panels.put("Vehicle Fleet",    vehiclePanel);
        panels.put("Reports & Logs",   reportsPanel);

        for (Map.Entry<String, JPanel> entry : panels.entrySet()) {
            contentArea.add(entry.getValue(), entry.getKey());
        }

        // 2. Build Sidebar
        JPanel sidebar = createSidebar();

        // 3. Build Status Bar
        JPanel statusBar = createStatusBar();

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentArea, BorderLayout.CENTER);
        root.add(statusBar, BorderLayout.SOUTH);

        setContentPane(root);
        showPanel("Dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(35, 42, 60)));

        // App Branding Header
        JPanel brandPanel = new JPanel(new BorderLayout(5, 5));
        brandPanel.setBackground(UITheme.BG_SIDEBAR);
        brandPanel.setBorder(new EmptyBorder(22, 18, 22, 18));

        JLabel titleLbl = new JLabel("SMART TRAFFIC");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLbl.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subLbl = new JLabel("v2.0 • MySQL • Potheri OSM");
        subLbl.setFont(UITheme.FONT_SMALL);
        subLbl.setForeground(UITheme.ACCENT_CYAN);

        brandPanel.add(titleLbl, BorderLayout.NORTH);
        brandPanel.add(subLbl, BorderLayout.SOUTH);

        // Navigation Menu
        JPanel menuPanel = new JPanel(new GridLayout(panels.size(), 1, 4, 4));
        menuPanel.setBackground(UITheme.BG_SIDEBAR);
        menuPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        for (String name : panels.keySet()) {
            JButton btn = new JButton(name);
            btn.setFont(UITheme.FONT_BOLD);
            btn.setForeground(UITheme.TEXT_SECONDARY);
            btn.setBackground(UITheme.BG_SIDEBAR);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setFocusPainted(false);
            btn.setBorder(new EmptyBorder(10, 14, 10, 14));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            btn.addActionListener(e -> showPanel(name));
            navButtons.put(name, btn);
            menuPanel.add(btn);
        }

        sidebar.add(brandPanel, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        return sidebar;
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setPreferredSize(new Dimension(0, 28));
        bar.setBackground(UITheme.BG_SIDEBAR);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(35, 42, 60)),
                new EmptyBorder(4, 16, 4, 16)
        ));

        JLabel lblDb = new JLabel("● Database: MySQL (smart_traffic on localhost:3306)");
        lblDb.setFont(UITheme.FONT_SMALL);
        lblDb.setForeground(UITheme.ACCENT_GREEN);

        JLabel lblEngine = new JLabel("Dijkstra & Simulation Engine: Active | Area: Potheri (603203)");
        lblEngine.setFont(UITheme.FONT_SMALL);
        lblEngine.setForeground(UITheme.TEXT_MUTED);

        bar.add(lblDb, BorderLayout.WEST);
        bar.add(lblEngine, BorderLayout.EAST);
        return bar;
    }

    private void showPanel(String name) {
        cardLayout.show(contentArea, name);

        // Update button active styles
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            if (entry.getKey().equals(name)) {
                entry.getValue().setBackground(UITheme.BG_CARD);
                entry.getValue().setForeground(UITheme.ACCENT_BLUE);
                entry.getValue().setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, UITheme.ACCENT_BLUE),
                        new EmptyBorder(10, 11, 10, 14)
                ));
            } else {
                entry.getValue().setBackground(UITheme.BG_SIDEBAR);
                entry.getValue().setForeground(UITheme.TEXT_SECONDARY);
                entry.getValue().setBorder(new EmptyBorder(10, 14, 10, 14));
            }
        }
    }
}
