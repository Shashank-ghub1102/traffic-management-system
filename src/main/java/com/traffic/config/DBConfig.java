package com.traffic.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates JDBC connections using environment-based configuration.
 * Never commit database credentials. Set DB_PASSWORD locally.
 */
public final class DBConfig {
    private DBConfig() {}

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    /**
     * Required: DB_PASSWORD
     * Optional: DB_HOST (localhost), DB_PORT (3306),
     * DB_NAME (smart_traffic), DB_USER (root).
     */
    public static Connection getConnection() throws SQLException {
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new SQLException(
                    "DB_PASSWORD is not set. Configure the MySQL password "
                    + "as an environment variable before starting the application."
            );
        }

        String host = env("DB_HOST", "localhost");
        String port = env("DB_PORT", "3306");
        String database = env("DB_NAME", "smart_traffic");
        String user = env("DB_USER", "root");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        return DriverManager.getConnection(url, user, password);
    }

    /** Tests database connectivity without printing credentials. */
    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException exception) {
            System.err.println("[DBConfig] MySQL connection unavailable: "
                    + exception.getMessage());
            return false;
        }
    }
}
