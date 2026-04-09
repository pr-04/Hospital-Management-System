package com.hospital.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton JDBC connection manager.
 * Reads credentials from config.properties in the project root.
 */
public class DBConnection {

    private static Connection connection = null;

    private DBConnection() {}

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Properties props = new Properties();
                // Look for config.properties next to the working directory
                try (FileInputStream fis = new FileInputStream("config.properties")) {
                    props.load(fis);
                } catch (IOException e) {
                    System.err.println("[ERROR] Cannot read config.properties: " + e.getMessage());
                    System.exit(1);
                }

                String url      = props.getProperty("db.url");
                String username = props.getProperty("db.username");
                String password = props.getProperty("db.password");

                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(url, username, password);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] PostgreSQL JDBC Driver not found. Add the JAR to your classpath.");
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("[ERROR] Database connection failed: " + e.getMessage());
            System.exit(1);
        }
        return connection;
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("[WARN] Could not close DB connection: " + e.getMessage());
        }
    }
}
