package com.hospital;

import com.hospital.gui.LoginFrame;
import com.hospital.db.DBConnection;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point.
 *
 * Compile & Run (Windows):
 *   compile_and_run.bat
 */
public class Main {

    public static void main(String[] args) {
        // Setup Modern FlatLaf Look and Feel
        try {
            com.formdev.flatlaf.FlatDarkLaf.setup();
            // Global UI Tweaks
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("ProgressBar.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Component.focusWidth", 1);
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf, falling back to System L&F");
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Initialize Database connection and tables
        DBConnection.getConnection();
        com.hospital.db.DBInitializer.initialize();

        // Launch the Login GUI
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });

        // Ensure database connection is closed when closing the app
        Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::close));
    }
}
