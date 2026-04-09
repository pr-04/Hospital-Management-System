package com.hospital.gui;

import com.hospital.auth.LoginManager;
import com.hospital.db.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private JTextField userField;
    private JPasswordField passField;

    public LoginFrame() {
        setTitle("Hospital Management System - Secure Login");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main Container with padding
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(new Color(30, 30, 45));
        container.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        // Header Section
        JLabel iconLabel = new JLabel("🏥", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 64));
        gbc.gridy = 0;
        container.add(iconLabel, gbc);

        JLabel titleLabel = new JLabel("HOSPITAL SYSTEM", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        container.add(titleLabel, gbc);

        JLabel subtitleLabel = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(150, 150, 170));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 30, 0);
        container.add(subtitleLabel, gbc);

        // Form Section
        gbc.insets = new Insets(5, 0, 5, 0);
        
        JLabel userLabel = new JLabel("Username");
        userLabel.setForeground(new Color(200, 200, 220));
        gbc.gridy = 3;
        container.add(userLabel, gbc);
        
        userField = new JTextField();
        userField.setPreferredSize(new Dimension(0, 40));
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridy = 4;
        container.add(userField, gbc);
        
        JLabel passLabel = new JLabel("Password");
        passLabel.setForeground(new Color(200, 200, 220));
        gbc.gridy = 5;
        gbc.insets = new Insets(15, 0, 5, 0);
        container.add(passLabel, gbc);
        
        passField = new JPasswordField();
        passField.setPreferredSize(new Dimension(0, 40));
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridy = 6;
        gbc.insets = new Insets(5, 0, 30, 0);
        container.add(passField, gbc);
        
        // Action Button
        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setPreferredSize(new Dimension(0, 45));
        loginBtn.setBackground(new Color(60, 120, 240));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.addActionListener(e -> attemptLogin());
        
        // Enter key to login
        getRootPane().setDefaultButton(loginBtn);
        
        gbc.gridy = 7;
        gbc.insets = new Insets(10, 0, 10, 0);
        container.add(loginBtn, gbc);

        add(container);
    }
    
    private void attemptLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all credentials.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String hash = LoginManager.sha256(password);
        String sql = "SELECT role FROM admin_users WHERE username=? AND password=?";
        
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("role");
                    new MainFrame(username, role).setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
