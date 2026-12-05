package com.traffic.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton JDBC connection manager for MySQL.
 *
 * CONFIGURE YOUR MySQL credentials in the constants below before running.
 */
public class DBConfig {

    // ── Configure these to match your MySQL installation ──────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "smart_traffic";
    private static final String USER     = "root";
    private static final String PASSWORD = "***REMOVED***";       // change if needed
    // ─────────────────────────────────────────────────────────────

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[DBConfig] MySQL JDBC driver not found: " + e.getMessage());
        }
    }

    /**
     * Returns a new JDBC connection to the smart_traffic database.
     *
     * @return Connection
     * @throws SQLException on failure
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Tests connectivity and prints a status message. Called on app startup.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("[DBConfig] Connection test FAILED: " + e.getMessage());
            return false;
        }
    }
}
