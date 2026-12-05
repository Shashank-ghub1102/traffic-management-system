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
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.traffic.controller.JunctionController;
import com.traffic.controller.VehicleController;
import com.traffic.model.Junction;
import com.traffic.model.Vehicle;
import com.traffic.ui.UITheme;

/**
 * Management panel for Simulated Vehicles in the Potheri network.
 */
public class VehiclePanel extends JPanel {

    private final VehicleController vehicleCtrl = new VehicleController();
    private final JunctionController juncCtrl = new JunctionController();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public VehiclePanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header & Actions
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BG_DARK);

        JLabel title = new JLabel("Simulated Vehicle Fleet");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UITheme.BG_DARK);

        JButton btnAdd = UITheme.createPrimaryButton("+ Add Vehicle");
        btnAdd.addActionListener(e -> showAddDialog());

        JButton btnDelete = UITheme.createDangerButton("Delete Selected");
        btnDelete.addActionListener(e -> deleteSelected());

        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());

        actionPanel.add(btnAdd);
        actionPanel.add(btnDelete);
        actionPanel.add(btnRefresh);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(actionPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Type", "Source Junction", "Destination Junction", "Current Location", "Status"};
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
        List<Vehicle> list = vehicleCtrl.getAllVehicles();
        for (Vehicle v : list) {
            tableModel.addRow(new Object[]{
                    v.getVehicleId(),
                    v.getType(),
                    Junction.displayName(v.getSourceName(), v.getSourceJunction()),
                    Junction.displayName(v.getDestinationName(), v.getDestinationJunction()),
                    Junction.displayName(v.getCurrentName(), v.getCurrentJunction()),
                    v.getStatus()
            });
        }
    }

    private void showAddDialog() {
        List<Junction> junctions = juncCtrl.getAllJunctions();
        if (junctions.size() < 2) {
            JOptionPane.showMessageDialog(this, "Need at least 2 junctions to spawn a vehicle.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<String> cmbType = new JComboBox<>(new String[]{"CAR", "BUS", "TRUCK", "MOTORCYCLE"});
        JComboBox<Junction> cmbSrc = new JComboBox<>(junctions.toArray(Junction[]::new));
        JComboBox<Junction> cmbDst = new JComboBox<>(junctions.toArray(Junction[]::new));

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Vehicle Type:"));
        panel.add(cmbType);
        panel.add(new JLabel("Origin Junction:"));
        panel.add(cmbSrc);
        panel.add(new JLabel("Destination Junction:"));
        panel.add(cmbDst);

        int result = JOptionPane.showConfirmDialog(this, panel, "Spawn New Vehicle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String type = (String) cmbType.getSelectedItem();
            Junction src = (Junction) cmbSrc.getSelectedItem();
            Junction dst = (Junction) cmbDst.getSelectedItem();
            if (src.getJunctionId() == dst.getJunctionId()) {
                JOptionPane.showMessageDialog(this, "Origin and Destination cannot be the same.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (vehicleCtrl.addVehicle(type, src.getJunctionId(), dst.getJunctionId())) {
                loadData();
                JOptionPane.showMessageDialog(this, "Vehicle created successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to create vehicle.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (vehicleCtrl.deleteVehicle(id)) {
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete vehicle.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
