package com.hospital.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    
    private String loggedInUser;
    private String loggedInRole;

    public MainFrame(String user, String role) {
        this.loggedInUser = user;
        this.loggedInRole = role;
        
        setTitle("Hospital Management System - Dashboard");
        setSize(1300, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Root panel with padding
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(25, 25, 35));

        // Header Section
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(20, 25, 20, 25));
        
        JLabel titleLabel = new JLabel("🏥 HMS DASHBOARD");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userInfoPanel.setOpaque(false);
        
        JLabel userLabel = new JLabel("Welcome, " + loggedInUser + " (" + loggedInRole + ")");
        userLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 15));
        userLabel.setForeground(new Color(200, 200, 220));
        userInfoPanel.add(userLabel);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.putClientProperty("JButton.buttonType", "roundRect");
        logoutBtn.setBackground(new Color(228, 63, 90));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        userInfoPanel.add(logoutBtn);
        headerPanel.add(userInfoPanel, BorderLayout.EAST);
        
        root.add(headerPanel, BorderLayout.NORTH);
        
        // Content Area (Tabbed Pane)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.putClientProperty("JTabbedPane.tabHeight", 45);
        tabbedPane.putClientProperty("JTabbedPane.showTabSeparators", true);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Add padding around tabs
        JPanel tabContainer = new JPanel(new BorderLayout());
        tabContainer.setOpaque(false);
        tabContainer.setBorder(new EmptyBorder(0, 15, 15, 15));
        tabContainer.add(tabbedPane, BorderLayout.CENTER);
        
        tabbedPane.addTab("  Patients  ", new PatientPanel());
        tabbedPane.addTab("  Doctors  ", new DoctorPanel());
        tabbedPane.addTab("  Appointments  ", new AppointmentPanel());
        tabbedPane.addTab("  Billing & Revenue  ", new BillingPanel());
        
        root.add(tabContainer, BorderLayout.CENTER);
        
        add(root);
    }
}
