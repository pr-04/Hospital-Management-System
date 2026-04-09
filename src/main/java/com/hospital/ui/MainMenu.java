package com.hospital.ui;

import java.util.Scanner;

/**
 * Top-level menu that routes to each sub-module.
 */
public class MainMenu {

    private final Scanner        sc;
    private final PatientUI      patientUI;
    private final DoctorUI       doctorUI;
    private final AppointmentUI  appointmentUI;
    private final BillingUI      billingUI;
    private final String         loggedInUser;

    public MainMenu(Scanner sc, String loggedInUser) {
        this.sc            = sc;
        this.loggedInUser  = loggedInUser;
        this.patientUI     = new PatientUI(sc);
        this.doctorUI      = new DoctorUI(sc);
        this.appointmentUI = new AppointmentUI(sc);
        this.billingUI     = new BillingUI(sc);
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n╔══════════════════════════════════════════╗");
            System.out.println("║     ★  HOSPITAL MANAGEMENT SYSTEM  ★    ║");
            System.out.println("║           Logged in: " + String.format("%-20s", loggedInUser) + "║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║  1.  Patient Management                  ║");
            System.out.println("║  2.  Doctor Management                   ║");
            System.out.println("║  3.  Appointment Management              ║");
            System.out.println("║  4.  Billing Management                  ║");
            System.out.println("║  0.  Logout / Exit                       ║");
            System.out.println("╚══════════════════════════════════════════╝");
            System.out.print("Select module: ");

            int choice;
            try { choice = Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { choice = -1; }

            switch (choice) {
                case 1 -> patientUI.show();
                case 2 -> doctorUI.show();
                case 3 -> appointmentUI.show();
                case 4 -> billingUI.show();
                case 0 -> {
                    System.out.println("\nGoodbye, " + loggedInUser + "!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please enter 0-4.");
            }
        }
    }
}
