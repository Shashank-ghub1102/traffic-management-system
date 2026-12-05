package com.traffic;

import com.traffic.config.DBConfig;
import com.traffic.ui.MainFrame;

import javax.swing.*;

/** Application entry point for the Smart Traffic Management and Emergency Response System. */
public class Main {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception exception) {
            System.err.println("[Main] Could not set Nimbus look and feel: "
                    + exception.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            boolean dbConnected = DBConfig.testConnection();

            if (!dbConnected) {
                JOptionPane.showMessageDialog(
                        null,
                        "Could not connect to the MySQL database 'smart_traffic' "
                        + "on localhost:3306.\n\n"
                        + "Check that:\n"
                        + "1. MySQL Server is running.\n"
                        + "2. You have executed sql/schema.sql and sql/seed.sql.\n"
                        + "3. DB_HOST, DB_PORT, DB_NAME, DB_USER and DB_PASSWORD "
                        + "are configured in your environment.\n"
                        + "4. The database credentials are valid.\n\n"
                        + "The application will still open in offline view mode. "
                        + "Database-backed features require a valid connection.",
                        "MySQL Connection Warning",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
