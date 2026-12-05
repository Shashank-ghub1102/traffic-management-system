package com.traffic.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.traffic.controller.ReportController;
import com.traffic.model.Report;
import com.traffic.ui.UITheme;

/**
 * Historical Simulation Reports & System Analytics Panel.
 */
public class ReportsPanel extends JPanel {

    private final ReportController reportCtrl = new ReportController();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public ReportsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header & Actions
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BG_DARK);

        JLabel title = new JLabel("System Analytics & Historical Reports");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UITheme.BG_DARK);

        JButton btnSnapshot = UITheme.createSuccessButton("📸 Generate System Snapshot");
        btnSnapshot.addActionListener(e -> generateSnapshot());

        JButton btnDelete = UITheme.createDangerButton("Delete Selected");
        btnDelete.addActionListener(e -> deleteSelected());

        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());

        actionPanel.add(btnSnapshot);
        actionPanel.add(btnDelete);
        actionPanel.add(btnRefresh);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(actionPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Report Type", "Junctions", "Roads", "Moving Vehicles", "Closed Roads", "Active Incidents", "Emergencies", "Notes", "Generated At"};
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
        List<Report> list = reportCtrl.getAllReports();
        for (Report r : list) {
            tableModel.addRow(new Object[]{
                    r.getReportId(),
                    r.getReportType(),
                    r.getTotalJunctions(),
                    r.getTotalRoads(),
                    r.getActiveVehicles(),
                    r.getCongestedRoads(),
                    r.getActiveIncidents(),
                    r.getEmergencyUnits(),
                    r.getNotes(),
                    r.getGeneratedAt()
            });
        }
    }

    private void generateSnapshot() {
        String notes = JOptionPane.showInputDialog(this, "Enter optional notes for this snapshot:", "Generate Report", JOptionPane.PLAIN_MESSAGE);
        if (notes != null) {
            if (reportCtrl.generateSnapshot("TRAFFIC_SNAPSHOT", notes)) {
                loadData();
                JOptionPane.showMessageDialog(this, "System snapshot recorded successfully to MySQL.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to generate snapshot.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a report to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (reportCtrl.deleteReport(id)) {
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete report.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
