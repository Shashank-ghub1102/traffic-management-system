package com.traffic.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Modern Dark Design System for the Java Swing Desktop Application.
 */
public class UITheme {

    private static final String FONT_FAMILY = "Segoe UI";

    private UITheme() {
    }

    // Color Palette
    public static final Color BG_DARK        = new Color(18, 22, 34);
    public static final Color BG_CARD        = new Color(28, 34, 52);
    public static final Color BG_CARD_ALT    = new Color(36, 44, 68);
    public static final Color BG_SIDEBAR     = new Color(13, 16, 26);
    public static final Color TEXT_PRIMARY   = new Color(240, 244, 250);
    public static final Color TEXT_SECONDARY = new Color(156, 163, 175);
    public static final Color TEXT_MUTED     = new Color(107, 114, 128);

    public static final Color ACCENT_BLUE    = new Color(59, 130, 246);
    public static final Color ACCENT_GREEN   = new Color(34, 197, 94);
    public static final Color ACCENT_YELLOW  = new Color(234, 179, 8);
    public static final Color ACCENT_RED     = new Color(239, 68, 68);
    public static final Color ACCENT_PURPLE  = new Color(168, 85, 247);
    public static final Color ACCENT_CYAN    = new Color(6, 182, 212);

    // Fonts
    public static final Font FONT_TITLE   = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_HEADER  = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY    = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BOLD    = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL   = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_MAP_LABEL = new Font(FONT_FAMILY, Font.PLAIN, 9);
    public static final Font FONT_METRIC  = new Font(FONT_FAMILY, Font.BOLD, 26);

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_BLUE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createSuccessButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_GREEN);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_RED);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(BG_CARD_ALT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(45, 55, 80), 1),
                new EmptyBorder(12, 12, 12, 12)
        ));
        if (title != null && !title.isEmpty()) {
            JLabel lbl = new JLabel(title);
            lbl.setFont(FONT_HEADER);
            lbl.setForeground(TEXT_PRIMARY);
            card.add(lbl, BorderLayout.NORTH);
        }
        return card;
    }

    public static void styleTable(JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(45, 55, 80));
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(59, 130, 246, 120));
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_CARD_ALT);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(FONT_BOLD);
        header.setBorder(BorderFactory.createLineBorder(new Color(45, 55, 80)));

        for (int columnIndex = 0; columnIndex < table.getColumnCount(); columnIndex++) {
            String columnName = table.getColumnName(columnIndex).toLowerCase();
            int width = 100;
            if (columnName.contains("description")) width = 320;
            else if (columnName.contains("junction") || columnName.contains("location")
                || columnName.contains("destination") || columnName.contains("source")
                || columnName.contains("origin") || columnName.contains("road affected")
                || columnName.contains("green wave")) width = 190;
            else if (columnName.contains("status") || columnName.contains("state")
                || columnName.contains("override")) width = 125;
            table.getColumnModel().getColumn(columnIndex).setPreferredWidth(width);
        }

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Number.class, center);
    }
}
