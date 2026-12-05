package com.traffic;

import com.traffic.config.DBConfig;
import com.traffic.ui.MainFrame;

import javax.swing.*;

/**
 * Application Entry Point for Smart Traffic Management & Emergency Response System.
 */
public class Main {

    public static void main(String[] args) {
        // Set modern look and feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        // Launch UI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            boolean dbConnected = DBConfig.testConnection();

            if (!dbConnected) {
                JOptionPane.showMessageDialog(
                        null,
                        "Could not connect to MySQL database 'smart_traffic' on localhost:3306.\n\n"
                        + "Please ensure:\n"
                        + "1. MySQL Server is running.\n"
                        + "2. You have executed sql/schema.sql and sql/seed.sql.\n"
                        + "3. You have imported the real OSM network by running:\n"
                        + "   mvn compile exec:java -Dexec.mainClass=com.traffic.dao.NetworkImportTool\n"
                        + "4. Your password in DBConfig.java matches your MySQL root password.\n\n"
                        + "The application will still open in offline view mode, falling back to the\n"
                        + "bundled OSM GraphML dataset directly (no vehicles/signals in that mode).",
                        "MySQL Connection Warning",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
