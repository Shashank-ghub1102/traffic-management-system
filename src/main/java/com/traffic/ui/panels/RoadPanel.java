package com.traffic.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.traffic.controller.JunctionController;
import com.traffic.controller.RoadController;
import com.traffic.controller.VehicleController;
import com.traffic.model.Junction;
import com.traffic.model.Road;
import com.traffic.model.Vehicle;
import com.traffic.service.ClosureImpactService;
import com.traffic.service.RoutingService.RouteResult;
import com.traffic.ui.UITheme;

/**
 * Management panel for Roads (OSM Edges/Segments).
 */
public class RoadPanel extends JPanel {

    private final RoadController roadCtrl = new RoadController();
    private final JunctionController juncCtrl = new JunctionController();
    private final VehicleController vehicleCtrl = new VehicleController();
    private final ClosureImpactService impactService = new ClosureImpactService();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public RoadPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header & Actions
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BG_DARK);

        JLabel title = new JLabel("Road Network Segments (OSM Edges)");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UITheme.BG_DARK);

        JButton btnToggleStatus = UITheme.createSecondaryButton("Toggle OPEN / CLOSED");
        btnToggleStatus.addActionListener(e -> toggleStatus());

        JButton btnAdd = UITheme.createPrimaryButton("+ Add Road");
        btnAdd.addActionListener(e -> showAddDialog());

        JButton btnDelete = UITheme.createDangerButton("Delete Selected");
        btnDelete.addActionListener(e -> deleteSelected());

        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());

        actionPanel.add(btnToggleStatus);
        actionPanel.add(btnAdd);
        actionPanel.add(btnDelete);
        actionPanel.add(btnRefresh);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(actionPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Road Name", "Source Node Name", "Destination Node Name", "Distance (km)", "Capacity", "Type", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(UITheme.BG_CARD);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 55, 80)));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadData();
    }

    public final void loadData() {
        // Show a loading cursor so you know it's refreshing
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        javax.swing.SwingWorker<List<Road>, Void> worker = new javax.swing.SwingWorker<List<Road>, Void>() {
            @Override
            protected List<Road> doInBackground() throws Exception {
                // Fetch roads from database on background thread
                return roadCtrl.getAllRoads();
            }

            @Override
            protected void done() {
                try {
                    List<Road> list = get();
                    tableModel.setRowCount(0); // Clear old rows safely

                    for (Road r : list) {
                        tableModel.addRow(new Object[]{
                                r.getRoadId(),
                                r.getRoadName(),
                                Junction.displayName(r.getSourceName(), r.getSourceJunction()),
                                Junction.displayName(r.getDestinationName(), r.getDestinationJunction()),
                                r.getDistance(),
                                r.getCapacity(),
                                r.getRoadType(),
                                r.getStatus()
                        });
                    }
                    tableModel.fireTableDataChanged(); // Force table to redraw with new data
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(RoadPanel.this, "Failed to refresh data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    setCursor(java.awt.Cursor.getDefaultCursor()); // Restore normal mouse cursor
                }
            }
        };

        worker.execute();
    }
    private void toggleStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a road to toggle status.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 1. Get data from the table while still on the UI thread
        int id = (int) tableModel.getValueAt(row, 0);
        String currentStatus = (String) tableModel.getValueAt(row, 7);
        String newStatus = "OPEN".equalsIgnoreCase(currentStatus) ? "CLOSED" : "OPEN";

        // 2. Change cursor to loading so the user knows it's working
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        // 3. Run the heavy routing and database operations on a background thread
        javax.swing.SwingWorker<Void, Void> worker = new javax.swing.SwingWorker<Void, Void>() {
            private boolean isSuccess = false;
            private Road road = null;
            private ClosureImpactService.ComparisonResult comparison = null;

            @Override
            protected Void doInBackground() throws Exception {
                if (!"CLOSED".equalsIgnoreCase(newStatus)) {
                    // Fast path: Re-opening the road
                    isSuccess = roadCtrl.toggleRoadStatus(id, newStatus);
                } else {
                    // Heavy path: Closing the road (requires route snapshots & comparison)
                    road = roadCtrl.getRoadById(id);
                    List<Vehicle> vehicles = vehicleCtrl.getAllVehicles();
                    Map<Integer, RouteResult> beforeRoutes = impactService.snapshotRoutes(vehicles);

                    isSuccess = roadCtrl.toggleRoadStatus(id, newStatus);

                    // If DB update succeeded, recalculate all alternate routes
                    if (isSuccess && road != null) {
                        comparison = impactService.compare(vehicles, beforeRoutes, road.getSourceJunction(), road.getDestinationJunction());
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                // 4. Update the UI back on the main thread once the background task finishes
                setCursor(java.awt.Cursor.getDefaultCursor());

                if (!isSuccess) {
                    JOptionPane.showMessageDialog(RoadPanel.this, "Failed to update road status.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                loadData(); // Refresh the table

                if ("CLOSED".equalsIgnoreCase(newStatus) && road != null && comparison != null) {
                    showComparisonDialog(road, comparison);
                }
            }
        };

        worker.execute(); // Start the background thread
    }
    private void showComparisonDialog(Road road, ClosureImpactService.ComparisonResult cmp) {
        StringBuilder sb = new StringBuilder();
                sb.append("Road CLOSED: ").append(road.getRoadName())
                    .append("  (").append(Junction.displayName(road.getSourceName(), road.getSourceJunction()))
                    .append(" -> ").append(Junction.displayName(road.getDestinationName(), road.getDestinationJunction())).append(")\n\n");
        sb.append("Vehicles affected: ").append(cmp.affectedCount).append('\n');
        sb.append(String.format("Fleet distance:  %.2f km  ->  %.2f km%n", cmp.totalBaseKm, cmp.totalNewKm));
        sb.append(String.format("Fleet time:      %.1f min  ->  %.1f min%n%n", cmp.totalBaseMin, cmp.totalNewMin));

        if (cmp.impacts.isEmpty()) {
            sb.append("No active vehicle routes used this road segment.");
        } else {
            sb.append("Rerouted vehicles:\n");
            for (ClosureImpactService.VehicleImpact vi : cmp.impacts) {
                String after = vi.afterFound
                        ? String.format("%.2f km / %.1f min", vi.newDistanceKm, vi.newMinutes)
                        : "NO ALTERNATE ROUTE";
                sb.append(String.format("  Vehicle #%d (%s): %.2f km / %.1f min  ->  %s%n",
                        vi.vehicleId, vi.vehicleType, vi.baseDistanceKm, vi.baseMinutes, after));
            }
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(480, 320));
        JOptionPane.showMessageDialog(this, scroll, "Before / After Rerouting Comparison", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAddDialog() {
        List<Junction> junctions = juncCtrl.getAllJunctions();
        if (junctions.size() < 2) {
            JOptionPane.showMessageDialog(this, "Need at least 2 junctions to create a road.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField txtName = new JTextField();
        JComboBox<Junction> cmbSrc = new JComboBox<>(junctions.toArray(Junction[]::new));
        JComboBox<Junction> cmbDst = new JComboBox<>(junctions.toArray(Junction[]::new));
        JTextField txtDist = new JTextField("0.5");
        JTextField txtCap  = new JTextField("300");
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"primary", "secondary", "tertiary", "residential"});

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.add(new JLabel("Road Name:"));
        panel.add(txtName);
        panel.add(new JLabel("Source Junction:"));
        panel.add(cmbSrc);
        panel.add(new JLabel("Destination Junction:"));
        panel.add(cmbDst);
        panel.add(new JLabel("Distance (km):"));
        panel.add(txtDist);
        panel.add(new JLabel("Capacity (veh/hr):"));
        panel.add(txtCap);
        panel.add(new JLabel("Road Type:"));
        panel.add(cmbType);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Road Segment",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = txtName.getText();
                Junction src = (Junction) cmbSrc.getSelectedItem();
                Junction dst = (Junction) cmbDst.getSelectedItem();
                if (src.getJunctionId() == dst.getJunctionId()) {
                    JOptionPane.showMessageDialog(this, "Source and Destination cannot be the same.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                double dist = Double.parseDouble(txtDist.getText().trim());
                int cap     = Integer.parseInt(txtCap.getText().trim());
                String type = (String) cmbType.getSelectedItem();

                if (roadCtrl.addRoad(name, src.getJunctionId(), dst.getJunctionId(), dist, cap, type, "OPEN")) {
                    loadData();
                    JOptionPane.showMessageDialog(this, "Road created successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to insert road into database.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid number: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a road to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete Road ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (roadCtrl.deleteRoad(id)) {
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete road.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
