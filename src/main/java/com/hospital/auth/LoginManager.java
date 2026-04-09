package com.hospital.auth;

import com.hospital.db.DBConnection;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Default credentials:  username=admin  password=admin123
 */
public class LoginManager {

    private String loggedInUser = null;
    private String loggedInRole = null;

    /** Returns true if login succeeds within 3 attempts. */
    public boolean login(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║   Hospital Management System Login   ║");
        System.out.println("╚══════════════════════════════════════╝");

        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.print("Username: ");
            String username = sc.nextLine().trim();
            System.out.print("Password: ");
            String password = sc.nextLine().trim();

            String hash = sha256(password);
            if (hash == null) {
                System.err.println("[ERROR] Could not hash password.");
                return false;
            }

            String sql = "SELECT role FROM admin_users WHERE username=? AND password=?";
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, hash);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        loggedInUser = username;
                        loggedInRole = rs.getString("role");
                        System.out.println("\n✔ Login successful! Welcome, " + username +
                                " [" + loggedInRole + "]");
                        return true;
                    }
                }
            } catch (SQLException e) {
                System.err.println("[LoginManager] DB error: " + e.getMessage());
                return false;
            }
            System.out.println("✘ Invalid credentials. Attempt " + attempt + "/3.");
        }
        System.out.println("Too many failed attempts. Exiting.");
        return false;
    }

    public String getLoggedInUser() { return loggedInUser; }
    public String getLoggedInRole() { return loggedInRole; }

    // ── SHA-256 helper ────────────────────────────────────────
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }
}
