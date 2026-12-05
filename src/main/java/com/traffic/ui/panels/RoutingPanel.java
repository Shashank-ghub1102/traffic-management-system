package com.traffic.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;

import com.traffic.controller.JunctionController;
import com.traffic.controller.RoutingController;
import com.traffic.model.Junction;
import com.traffic.model.Road;
import com.traffic.service.RoutingService.RouteResult;
import com.traffic.ui.UITheme;

/**
 * Interactive Dijkstra Routing & Path Analysis Panel.
 */
public class RoutingPanel extends JPanel {

    private final RoutingController routingCtrl = new RoutingController();
    private final JunctionController juncCtrl = new JunctionController();

    private final JComboBox<Junction> cmbSource      = new JComboBox<>();
    private final JComboBox<Junction> cmbDestination = new JComboBox<>();
    private final JCheckBox chkEmergency            = new JCheckBox("Emergency Vehicle Priority Routing (30% Speed Boost)");

    private final JLabel lblPathSummary = new JLabel("Select origin and destination to compute shortest route.");
    private final JLabel lblDistance    = new JLabel("—");
    private final JLabel lblTime        = new JLabel("—");
    private final JTextArea txtRoadPath = new JTextArea();

    public RoutingPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JLabel title = new JLabel("Dijkstra Shortest Path & Emergency Routing Engine");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        // Input Form
        JPanel formCard = UITheme.createCard("ROUTE CONFIGURATION");
        JPanel formGrid = new JPanel(new GridLayout(3, 2, 10, 10));
        formGrid.setBackground(UITheme.BG_CARD);

        JLabel lblSrc = new JLabel("Origin Node:");
        lblSrc.setForeground(UITheme.TEXT_PRIMARY);
        JLabel lblDst = new JLabel("Destination Node:");
        lblDst.setForeground(UITheme.TEXT_PRIMARY);

        chkEmergency.setForeground(UITheme.ACCENT_PURPLE);
        chkEmergency.setBackground(UITheme.BG_CARD);
        chkEmergency.setFont(UITheme.FONT_BOLD);

        JButton btnCompute = UITheme.createPrimaryButton("⚡ Calculate Dijkstra Route");
        btnCompute.addActionListener(e -> calculateRoute());

        formGrid.add(lblSrc);
        formGrid.add(cmbSource);
        formGrid.add(lblDst);
        formGrid.add(cmbDestination);
        formGrid.add(chkEmergency);
        formGrid.add(btnCompute);

        formCard.add(formGrid, BorderLayout.CENTER);

        // Results Card
        JPanel resultsCard = UITheme.createCard("OPTIMAL NAVIGATION PATH");
        JPanel statsPanel  = new JPanel(new GridLayout(1, 3, 10, 10));
        statsPanel.setBackground(UITheme.BG_CARD);

        JPanel p1 = new JPanel(new BorderLayout(4, 4));
        p1.setBackground(UITheme.BG_CARD_ALT);
        p1.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel l1 = new JLabel("Total Distance");
        l1.setFont(UITheme.FONT_SMALL);
        l1.setForeground(UITheme.TEXT_SECONDARY);
        lblDistance.setFont(UITheme.FONT_METRIC);
        lblDistance.setForeground(UITheme.ACCENT_CYAN);
        p1.add(l1, BorderLayout.NORTH);
        p1.add(lblDistance, BorderLayout.CENTER);

        JPanel p2 = new JPanel(new BorderLayout(4, 4));
        p2.setBackground(UITheme.BG_CARD_ALT);
        p2.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel l2 = new JLabel("Estimated Travel Time");
        l2.setFont(UITheme.FONT_SMALL);
        l2.setForeground(UITheme.TEXT_SECONDARY);
        lblTime.setFont(UITheme.FONT_METRIC);
        lblTime.setForeground(UITheme.ACCENT_GREEN);
        p2.add(l2, BorderLayout.NORTH);
        p2.add(lblTime, BorderLayout.CENTER);

        JPanel p3 = new JPanel(new BorderLayout(4, 4));
        p3.setBackground(UITheme.BG_CARD_ALT);
        p3.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel l3 = new JLabel("Navigation Status");
        l3.setFont(UITheme.FONT_SMALL);
        l3.setForeground(UITheme.TEXT_SECONDARY);
        lblPathSummary.setFont(UITheme.FONT_BOLD);
        lblPathSummary.setForeground(UITheme.TEXT_PRIMARY);
        p3.add(l3, BorderLayout.NORTH);
        p3.add(lblPathSummary, BorderLayout.CENTER);

        statsPanel.add(p1);
        statsPanel.add(p2);
        statsPanel.add(p3);

        txtRoadPath.setEditable(false);
        txtRoadPath.setBackground(UITheme.BG_CARD_ALT);
        txtRoadPath.setForeground(UITheme.TEXT_PRIMARY);
        txtRoadPath.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtRoadPath.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(txtRoadPath);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(45, 55, 80)));

        resultsCard.add(statsPanel, BorderLayout.NORTH);
        resultsCard.add(scroll, BorderLayout.CENTER);

        // Center split
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setBackground(UITheme.BG_DARK);
        center.add(formCard, BorderLayout.NORTH);
        center.add(resultsCard, BorderLayout.CENTER);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        loadJunctions();
    }

    public void loadJunctions() {
        List<Junction> junctions = juncCtrl.getAllJunctions();
        cmbSource.removeAllItems();
        cmbDestination.removeAllItems();
        for (Junction j : junctions) {
            cmbSource.addItem(j);
            cmbDestination.addItem(j);
        }
        ListCellRenderer<? super Junction> nodeRenderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Junction junction = (Junction) value;
                String name = junction == null ? "" : junction.getName();
                if (name != null && name.startsWith("Junction ")) name = "J" + junction.getJunctionId();
                else if (name != null && !name.isBlank()) name += " (J" + junction.getJunctionId() + ")";
                return super.getListCellRendererComponent(list, name, index, isSelected, cellHasFocus);
            }
        };
        cmbSource.setRenderer(nodeRenderer);
        cmbDestination.setRenderer(nodeRenderer);
        if (junctions.size() > 1) {
            cmbDestination.setSelectedIndex(1);
        }
    }

    private void calculateRoute() {
        Junction src = (Junction) cmbSource.getSelectedItem();
        Junction dst = (Junction) cmbDestination.getSelectedItem();
        if (src == null || dst == null) return;

        RouteResult res = routingCtrl.findRoute(src.getJunctionId(), dst.getJunctionId(), chkEmergency.isSelected());
        if (!res.found) {
            lblDistance.setText("—");
            lblTime.setText("—");
            lblPathSummary.setText("No navigable path (road closed or disconnected).");
            txtRoadPath.setText("No path found between " + src.getDisplayName() + " and " + dst.getDisplayName());
            return;
        }

        lblDistance.setText(res.totalDistanceKm + " km");
        lblTime.setText(res.estimatedMinutes + " min");
        lblPathSummary.setText(res.pathSummary);

        StringBuilder sb = new StringBuilder();
        sb.append("=================================================================\n");
        sb.append(" DIJKSTRA SHORTEST PATH NAVIGATION\n");
        sb.append(" Origin: ").append(src.getDisplayName()).append(" (ID: ").append(src.getJunctionId()).append(")\n");
        sb.append(" Destination: ").append(dst.getDisplayName()).append(" (ID: ").append(dst.getJunctionId()).append(")\n");
        sb.append(" Priority Mode: ").append(chkEmergency.isSelected() ? "EMERGENCY" : "NORMAL").append("\n");
        sb.append("=================================================================\n\n");

        sb.append("JUNCTION SEQUENCE (").append(res.junctionPath.size()).append(" hops):\n");
        for (int i = 0; i < res.junctionPath.size(); i++) {
            int jId = res.junctionPath.get(i);
            Junction j = juncCtrl.getJunctionById(jId);
            sb.append("  [").append(i + 1).append("] ")
              .append(j != null ? j.getDisplayName() : "J" + jId)
              .append(" (ID: ").append(jId).append(")\n");
        }

        sb.append("\nROAD SEGMENTS TRAVERSED:\n");
        for (Road r : res.roadPath) {
                        sb.append("  • ").append(r.getRoadName())
                            .append(" (").append(Junction.displayName(r.getSourceName(), r.getSourceJunction()))
                            .append(" -> ").append(Junction.displayName(r.getDestinationName(), r.getDestinationJunction()))
              .append(") | Dist: ").append(r.getDistance()).append(" km | Type: ").append(r.getRoadType())
              .append("\n");
        }

        txtRoadPath.setText(sb.toString());
    }
}
