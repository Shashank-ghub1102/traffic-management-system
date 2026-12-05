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

import com.traffic.controller.SignalController;
import com.traffic.model.TrafficSignal;
import com.traffic.ui.UITheme;

/**
 * Management panel for Traffic Signals & Manual Override.
 */
public class SignalPanel extends JPanel {

    private final SignalController signalCtrl = new SignalController();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public SignalPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header & Actions
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BG_DARK);

        JLabel title = new JLabel("Traffic Signals & Adaptive Controller");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UITheme.BG_DARK);

        JButton btnForceGreen = UITheme.createSuccessButton("Force GREEN");
        btnForceGreen.addActionListener(e -> setOverride("GREEN"));

        JButton btnForceRed = UITheme.createDangerButton("Force RED");
        btnForceRed.addActionListener(e -> setOverride("RED"));

        JButton btnReset = UITheme.createSecondaryButton("Reset to Auto Cycle");
        btnReset.addActionListener(e -> resetOverride());

        JButton btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());

        actionPanel.add(btnForceGreen);
        actionPanel.add(btnForceRed);
        actionPanel.add(btnReset);
        actionPanel.add(btnRefresh);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(actionPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"Signal ID", "Junction ID", "Red (s)", "Yellow (s)", "Green (s)", "Current State", "Manual Override"};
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
        List<TrafficSignal> list = signalCtrl.getAllSignals();
        for (TrafficSignal s : list) {
            tableModel.addRow(new Object[]{
                    s.getSignalId(),
                    s.getJunctionId(),
                    s.getRedTime(),
                    s.getYellowTime(),
                    s.getGreenTime(),
                    s.getCurrentState(),
                    s.isOverride() ? "YES (LOCKED)" : "NO (AUTO)"
            });
        }
    }

    private void setOverride(String state) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a signal row to override.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int junctionId = (int) tableModel.getValueAt(row, 1);
        if (signalCtrl.manualOverride(junctionId, state)) {
            loadData();
            JOptionPane.showMessageDialog(this, "Signal at junction " + junctionId + " overridden to " + state + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to set manual override.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetOverride() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a signal to reset.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int junctionId = (int) tableModel.getValueAt(row, 1);
        if (signalCtrl.resetOverride(junctionId)) {
            loadData();
            JOptionPane.showMessageDialog(this, "Signal restored to automatic cycle.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to reset signal.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
