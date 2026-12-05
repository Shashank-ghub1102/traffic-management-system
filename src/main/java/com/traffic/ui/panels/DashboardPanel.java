package com.traffic.ui.panels;

import com.traffic.controller.DashboardController;
import com.traffic.ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

/**
 * Executive Overview Dashboard Panel displaying KPI cards, active status counters, and system health.
 */
public class DashboardPanel extends JPanel {

    private final DashboardController controller = new DashboardController();

    private final JLabel lblJunctions   = new JLabel("0");
    private final JLabel lblRoads       = new JLabel("0");
    private final JLabel lblVehicles    = new JLabel("0");
    private final JLabel lblIncidents   = new JLabel("0");
    private final JLabel lblEmergencies = new JLabel("0");
    private final JLabel lblClosedRoads = new JLabel("0");

    public DashboardPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.BG_DARK);
        JLabel title = new JLabel("Traffic Control Center — Real-Time Operations Overview");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Real-world OpenStreetMap Network (Potheri Area PIN 603203) & MySQL Data Store");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        // Metric Grid
        JPanel grid = new JPanel(new GridLayout(2, 3, 15, 15));
        grid.setBackground(UITheme.BG_DARK);

        grid.add(createMetricCard("TOTAL JUNCTIONS", lblJunctions, UITheme.ACCENT_CYAN));
        grid.add(createMetricCard("TOTAL ROADS", lblRoads, UITheme.ACCENT_BLUE));
        grid.add(createMetricCard("ACTIVE MOVING VEHICLES", lblVehicles, UITheme.ACCENT_GREEN));
        grid.add(createMetricCard("ACTIVE INCIDENTS", lblIncidents, UITheme.ACCENT_RED));
        grid.add(createMetricCard("ACTIVE EMERGENCY UNITS", lblEmergencies, UITheme.ACCENT_PURPLE));
        grid.add(createMetricCard("CLOSED / BLOCKED ROADS", lblClosedRoads, UITheme.ACCENT_YELLOW));

        // Action Toolbar
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(UITheme.BG_DARK);
        JButton btnRefresh = UITheme.createPrimaryButton("Refresh Metrics");
        btnRefresh.addActionListener(e -> refreshData());
        bottomPanel.add(btnRefresh);

        add(headerPanel, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_SECONDARY);

        valueLabel.setFont(UITheme.FONT_METRIC);
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        Map<String, Object> stats = controller.getDashboardStats();
        lblJunctions.setText(String.valueOf(stats.getOrDefault("totalJunctions", 0)));
        lblRoads.setText(String.valueOf(stats.getOrDefault("totalRoads", 0)));
        lblVehicles.setText(String.valueOf(stats.getOrDefault("activeVehicles", 0)));
        lblIncidents.setText(String.valueOf(stats.getOrDefault("activeIncidents", 0)));
        lblEmergencies.setText(String.valueOf(stats.getOrDefault("activeEmergencies", 0)));
        lblClosedRoads.setText(String.valueOf(stats.getOrDefault("closedRoads", 0)));
    }
}
