package com.hospital.db;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DBInitializer {

    public static void initialize() {
        System.out.println("[INFO] Initializing database schema and sample data...");
        try (Connection conn = DBConnection.getConnection()) {
            executeSQLFile(conn, "sql/schema.sql");
            executeSQLFile(conn, "sql/sample_data.sql");
            System.out.println("[INFO] Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("[ERROR] Failed to connect to database for initialization: " + e.getMessage());
        }
    }

    private static void executeSQLFile(Connection conn, String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                // Strip inline comments
                int commentIndex = line.indexOf("--");
                if (commentIndex >= 0) {
                    line = line.substring(0, commentIndex);
                }
                
                if (line.trim().isEmpty()) {
                    continue;
                }
                sb.append(line).append(" ");
                if (line.trim().endsWith(";")) {
                    String sql = sb.toString().trim();
                    try (Statement stmt = conn.createStatement()) {
                        stmt.execute(sql);
                    } catch (SQLException e) {
                        // Some errors might be okay (e.g., table already exists if not using IF NOT EXISTS)
                        // But we use IF NOT EXISTS so errors here might be worth noting.
                        if (!e.getMessage().contains("already exists") && !e.getMessage().contains("already a member")) {
                             System.err.println("[WARN] Error executing SQL: " + sql + " -> " + e.getMessage());
                        }
                    }
                    sb.setLength(0);
                }
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to read SQL file: " + filePath + " -> " + e.getMessage());
        }
    }
}
