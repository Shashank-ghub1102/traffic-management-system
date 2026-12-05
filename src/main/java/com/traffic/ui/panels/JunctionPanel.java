package com.traffic.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.traffic.controller.JunctionController;
import com.traffic.model.Junction;
import com.traffic.ui.UITheme;

/**
 * Management panel for OpenStreetMap Junctions (Nodes).
 */
public class JunctionPanel extends JPanel {

    private final JunctionController controller = new JunctionController();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(15);

    public JunctionPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header & Toolbar
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BG_DARK);

        JLabel title = new JLabel("Junction Management (OSM Nodes)");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UITheme.BG_DARK);

        JButton btnSearch = UITheme.createSecondaryButton("Search");
        btnSearch.addActionListener(e -> search());

        JButton btnAdd = UITheme.createPrimaryButton("+ Add Junction");
        btnAdd.addActionListener(e -> showAddDialog());

        JButton btnDelete = UITheme.createDangerButton("Delete Selected");
        btnDelete.addActionListener(e -> deleteSelected());

        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());

        actionPanel.add(new JLabel("Search: "));
        actionPanel.add(txtSearch);
        actionPanel.add(btnSearch);
        actionPanel.add(btnAdd);
        actionPanel.add(btnDelete);
        actionPanel.add(btnRefresh);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(actionPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Junction Node Name", "Latitude", "Longitude", "Location / Landmark"};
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
        List<Junction> list = controller.getAllJunctions();
        for (Junction j : list) {
            tableModel.addRow(new Object[]{
                    j.getJunctionId(),
                    j.getDisplayName(),
                    j.getLatitude(),
                    j.getLongitude(),
                    j.getLocation()
            });
        }
    }

    private void search() {
        tableModel.setRowCount(0);
        List<Junction> list = controller.searchJunctions(txtSearch.getText().trim());
        for (Junction j : list) {
            tableModel.addRow(new Object[]{
                    j.getJunctionId(),
                    j.getDisplayName(),
                    j.getLatitude(),
                    j.getLongitude(),
                    j.getLocation()
            });
        }
    }

    private void showAddDialog() {
        JTextField txtName = new JTextField();
        JTextField txtLat  = new JTextField();
        JTextField txtLon  = new JTextField();
        JTextField txtLoc  = new JTextField();

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("Junction Name:"));
        panel.add(txtName);
        panel.add(new JLabel("Latitude (e.g. 12.8231):"));
        panel.add(txtLat);
        panel.add(new JLabel("Longitude (e.g. 80.0456):"));
        panel.add(txtLon);
        panel.add(new JLabel("Location / Note:"));
        panel.add(txtLoc);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Junction",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = txtName.getText();
                double lat  = Double.parseDouble(txtLat.getText().trim());
                double lon  = Double.parseDouble(txtLon.getText().trim());
                String loc  = txtLoc.getText();
                if (controller.addJunction(name, lat, lon, loc)) {
                    loadData();
                    JOptionPane.showMessageDialog(this, "Junction added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to insert junction into database.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid number format: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a junction to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete Junction ID " + id + "? Connected roads will be removed.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (controller.deleteJunction(id)) {
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete junction.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
