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

import com.traffic.controller.EmergencyController;
import com.traffic.controller.JunctionController;
import com.traffic.model.EmergencyVehicle;
import com.traffic.model.Junction;
import com.traffic.ui.UITheme;

/**
 * Emergency Response & Green Corridor Dispatch Panel.
 */
public class EmergencyPanel extends JPanel {

    private final EmergencyController emergencyCtrl = new EmergencyController();
    private final JunctionController juncCtrl = new JunctionController();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public EmergencyPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header & Actions
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BG_DARK);

        JLabel title = new JLabel("Emergency Response & Green Corridors");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UITheme.BG_DARK);

        JButton btnDispatch = UITheme.createDangerButton("Dispatch Emergency Unit");
        btnDispatch.addActionListener(e -> showDispatchDialog());

        JButton btnArrived = UITheme.createSuccessButton("✓ Mark ARRIVED");
        btnArrived.addActionListener(e -> updateStatus("ARRIVED"));

        JButton btnCancel = UITheme.createSecondaryButton("Cancel Dispatch");
        btnCancel.addActionListener(e -> updateStatus("CANCELLED"));

        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());

        actionPanel.add(btnDispatch);
        actionPanel.add(btnArrived);
        actionPanel.add(btnCancel);
        actionPanel.add(btnRefresh);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(actionPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Unit Type", "Vehicle Number", "Origin", "Destination", "Priority", "Status", "Green Wave Route", "Dispatched At"};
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
        List<EmergencyVehicle> list = emergencyCtrl.getAllEmergencyVehicles();
        for (EmergencyVehicle ev : list) {
            tableModel.addRow(new Object[]{
                    ev.getEmergencyId(),
                    ev.getVehicleType(),
                    ev.getVehicleNumber(),
                    Junction.displayName(ev.getCurrentName(), ev.getCurrentJunction()),
                    Junction.displayName(ev.getDestinationName(), ev.getDestinationJunction()),
                    ev.getPriority(),
                    ev.getStatus(),
                    ev.getRoutePath(),
                    ev.getDispatchedAt()
            });
        }
    }

    private void showDispatchDialog() {
        List<Junction> junctions = juncCtrl.getAllJunctions();
        if (junctions.size() < 2) {
            JOptionPane.showMessageDialog(this, "Need at least 2 junctions to dispatch an emergency vehicle.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<String> cmbType = new JComboBox<>(new String[]{"AMBULANCE", "FIRE_TRUCK", "POLICE", "RESCUE_SQUAD"});
        JTextField txtNumber = new JTextField("TN-19-EM-" + (1000 + (int)(Math.random()*9000)));
        JComboBox<Junction> cmbSrc = new JComboBox<>(junctions.toArray(Junction[]::new));
        JComboBox<Junction> cmbDst = new JComboBox<>(junctions.toArray(Junction[]::new));
        JComboBox<String> cmbPriority = new JComboBox<>(new String[]{"CRITICAL", "HIGH", "MEDIUM"});

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.add(new JLabel("Emergency Vehicle:"));
        panel.add(cmbType);
        panel.add(new JLabel("Vehicle Number:"));
        panel.add(txtNumber);
        panel.add(new JLabel("Dispatch Station (Origin):"));
        panel.add(cmbSrc);
        panel.add(new JLabel("Incident Site (Destination):"));
        panel.add(cmbDst);
        panel.add(new JLabel("Priority:"));
        panel.add(cmbPriority);

        int result = JOptionPane.showConfirmDialog(this, panel, "Emergency Dispatch & Priority Routing",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String type = (String) cmbType.getSelectedItem();
            String num  = txtNumber.getText();
            Junction src = (Junction) cmbSrc.getSelectedItem();
            Junction dst = (Junction) cmbDst.getSelectedItem();
            String pri  = (String) cmbPriority.getSelectedItem();

            if (src.getJunctionId() == dst.getJunctionId()) {
                JOptionPane.showMessageDialog(this, "Station and destination cannot be identical.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (emergencyCtrl.dispatchEmergency(type, num, src.getJunctionId(), dst.getJunctionId(), pri)) {
                loadData();
                JOptionPane.showMessageDialog(this, "Emergency Unit dispatched! Green Wave priority activated on path.", "Dispatched", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to dispatch emergency unit.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateStatus(String status) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an emergency unit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (emergencyCtrl.updateStatus(id, status)) {
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update status.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
