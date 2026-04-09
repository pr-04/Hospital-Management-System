package com.hospital.ui;

import com.hospital.model.Appointment;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;

import java.util.List;
import java.util.Scanner;

public class AppointmentUI {

    private final AppointmentService service = new AppointmentService();
    private final PatientService     pSvc    = new PatientService();
    private final DoctorService      dSvc    = new DoctorService();
    private final Scanner sc;

    public AppointmentUI(Scanner sc) { this.sc = sc; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n┌──────────────────────────────┐");
            System.out.println("│     APPOINTMENT  MENU        │");
            System.out.println("├──────────────────────────────┤");
            System.out.println("│ 1. Book Appointment          │");
            System.out.println("│ 2. View All Appointments     │");
            System.out.println("│ 3. View by ID                │");
            System.out.println("│ 4. Update Status             │");
            System.out.println("│ 5. Update Appointment        │");
            System.out.println("│ 6. Delete Appointment        │");
            System.out.println("│ 0. Back                      │");
            System.out.println("└──────────────────────────────┘");
            System.out.print("Choice: ");
            int choice = readInt();
            switch (choice) {
                case 1 -> bookAppointment();
                case 2 -> viewAll();
                case 3 -> viewById();
                case 4 -> updateStatus();
                case 5 -> updateAppointment();
                case 6 -> deleteAppointment();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void bookAppointment() {
        System.out.println("\n── Book New Appointment ──");

        // Show quick patient list
        System.out.println("── Patients ──");
        pSvc.getAllPatients().forEach(p -> System.out.println("  " + p.getId() + ". " + p.getName()));
        System.out.print("Patient ID : "); int pid = readInt();

        // Show quick doctor list
        System.out.println("── Doctors ──");
        dSvc.getAllDoctors().forEach(d -> System.out.println("  " + d.getId() + ". " + d.getName() + " [" + d.getSpecialization() + "]"));
        System.out.print("Doctor ID  : "); int did = readInt();

        System.out.print("Date (YYYY-MM-DD): ");  String date  = sc.nextLine().trim();
        System.out.print("Time (HH:MM)     : ");  String time  = sc.nextLine().trim();
        System.out.print("Notes (optional) : ");  String notes = sc.nextLine().trim();

        Appointment a = new Appointment(0, pid, did, date, time, "Scheduled", notes);
        System.out.println(service.addAppointment(a));
    }

    private void viewAll() {
        List<Appointment> list = service.getAllAppointments();
        if (list.isEmpty()) { System.out.println("No appointments found."); return; }
        printHeader();
        list.forEach(a -> System.out.println(a));
        System.out.println("Total: " + list.size() + " appointment(s).");
    }

    private void viewById() {
        System.out.print("Appointment ID: "); int id = readInt();
        Appointment a = service.getById(id);
        if (a == null) { System.out.println("Not found."); return; }
        printHeader();
        System.out.println(a);
    }

    private void updateStatus() {
        System.out.print("Appointment ID: "); int id = readInt();
        System.out.println("Status options: Scheduled / Completed / Cancelled");
        System.out.print("New status: "); String status = sc.nextLine().trim();
        System.out.println(service.updateStatus(id, status));
    }

    private void updateAppointment() {
        System.out.print("Appointment ID to update: "); int id = readInt();
        Appointment existing = service.getById(id);
        if (existing == null) { System.out.println("Not found."); return; }
        System.out.println("Current: " + existing);
        System.out.println("(Press Enter to keep current value)");

        Appointment a = new Appointment();
        a.setId(id);

        System.out.print("Date [" + existing.getDate() + "]: ");
        String date = sc.nextLine().trim();
        a.setDate(date.isBlank() ? existing.getDate() : date);

        System.out.print("Time [" + existing.getTime() + "]: ");
        String time = sc.nextLine().trim();
        a.setTime(time.isBlank() ? existing.getTime() : time);

        System.out.print("Doctor ID [" + existing.getDoctorId() + "]: ");
        String didStr = sc.nextLine().trim();
        a.setDoctorId(didStr.isBlank() ? existing.getDoctorId() : Integer.parseInt(didStr));

        System.out.print("Patient ID [" + existing.getPatientId() + "]: ");
        String pidStr = sc.nextLine().trim();
        a.setPatientId(pidStr.isBlank() ? existing.getPatientId() : Integer.parseInt(pidStr));

        System.out.print("Status [" + existing.getStatus() + "]: ");
        String status = sc.nextLine().trim();
        a.setStatus(status.isBlank() ? existing.getStatus() : status);

        System.out.print("Notes [" + existing.getNotes() + "]: ");
        String notes = sc.nextLine().trim();
        a.setNotes(notes.isBlank() ? existing.getNotes() : notes);

        System.out.println(service.updateAppointment(a));
    }

    private void deleteAppointment() {
        System.out.print("Appointment ID to delete: "); int id = readInt();
        System.out.print("Are you sure? (yes/no): ");
        if (sc.nextLine().trim().equalsIgnoreCase("yes"))
            System.out.println(service.deleteAppointment(id));
        else System.out.println("Cancelled.");
    }

    private void printHeader() {
        System.out.println("────────────────────────────────────────────────────────────────────────────────────");
        System.out.printf("%-6s %-20s %-20s %-12s %-7s %-12s %s%n",
                "ID", "Patient", "Doctor", "Date", "Time", "Status", "Notes");
        System.out.println("────────────────────────────────────────────────────────────────────────────────────");
    }

    private int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
