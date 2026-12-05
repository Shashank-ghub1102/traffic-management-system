package com.traffic.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.traffic.controller.IncidentController;
import com.traffic.controller.RoadController;
import com.traffic.model.Incident;
import com.traffic.model.Road;
import com.traffic.ui.UITheme;

/**
 * Incident Management Panel (Accidents, Road Work, Closures).
 */
public class IncidentPanel extends JPanel {

    private final IncidentController incidentCtrl = new IncidentController();
    private final RoadController roadCtrl = new RoadController();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public IncidentPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header & Actions
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BG_DARK);

        JLabel title = new JLabel("Road Incidents & Hazard Management");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UITheme.BG_DARK);

        JButton btnReport = UITheme.createPrimaryButton("+ Report Incident");
        btnReport.addActionListener(e -> showReportDialog());

        JButton btnResolve = UITheme.createSuccessButton("✓ Mark Resolved");
        btnResolve.addActionListener(e -> resolveSelected());

        JButton btnDelete = UITheme.createDangerButton("Delete");
        btnDelete.addActionListener(e -> deleteSelected());

        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());

        actionPanel.add(btnReport);
        actionPanel.add(btnResolve);
        actionPanel.add(btnDelete);
        actionPanel.add(btnRefresh);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(actionPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Road Affected", "Type", "Severity", "Status", "Description", "Reported At", "Resolved At"};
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
        tableModel.setRowCount(0);
        List<Incident> list = incidentCtrl.getAllIncidents();
        for (Incident inc : list) {
            tableModel.addRow(new Object[]{
                    inc.getIncidentId(),
                    inc.getRoadName() + " (" + inc.getRoadId() + ")",
                    inc.getType(),
                    inc.getSeverity(),
                    inc.getStatus(),
                    inc.getDescription(),
                    inc.getReportedAt(),
                    inc.getResolvedAt() != null ? inc.getResolvedAt() : "—"
            });
        }
    }

    private void showReportDialog() {
        List<Road> roads = roadCtrl.getAllRoads();
        if (roads.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No roads available in database.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<Road> cmbRoad = new JComboBox<>(roads.toArray(new Road[0]));
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"ACCIDENT", "ROAD_WORK", "CONGESTION", "VEHICLE_BREAKDOWN", "FLOODING"});
        JComboBox<String> cmbSev  = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH", "CRITICAL"});
        JTextField txtDesc = new JTextField();

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("Road:"));
        panel.add(cmbRoad);
        panel.add(new JLabel("Incident Type:"));
        panel.add(cmbType);
        panel.add(new JLabel("Severity:"));
        panel.add(cmbSev);
        panel.add(new JLabel("Description:"));
        panel.add(txtDesc);

        int result = JOptionPane.showConfirmDialog(this, panel, "Report New Incident",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            Road road = (Road) cmbRoad.getSelectedItem();
            String type = (String) cmbType.getSelectedItem();
            String sev  = (String) cmbSev.getSelectedItem();
            String desc = txtDesc.getText();

            if (incidentCtrl.reportIncident(road.getRoadId(), type, sev, desc)) {
                loadData();
                JOptionPane.showMessageDialog(this, "Incident reported successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to record incident.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resolveSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an incident to resolve.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int incId = (int) tableModel.getValueAt(row, 0);
        if (incidentCtrl.resolveIncident(incId, 0)) {
            loadData();
            JOptionPane.showMessageDialog(this, "Incident marked as RESOLVED.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to resolve incident.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an incident to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (incidentCtrl.deleteIncident(id)) {
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete incident.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
