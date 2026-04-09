package com.hospital.ui;

import com.hospital.model.Doctor;
import com.hospital.service.DoctorService;

import java.util.List;
import java.util.Scanner;

public class DoctorUI {

    private final DoctorService service = new DoctorService();
    private final Scanner sc;

    public DoctorUI(Scanner sc) { this.sc = sc; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n┌──────────────────────────────┐");
            System.out.println("│        DOCTOR  MENU          │");
            System.out.println("├──────────────────────────────┤");
            System.out.println("│ 1. Add Doctor                │");
            System.out.println("│ 2. View All Doctors          │");
            System.out.println("│ 3. Search by Specialization  │");
            System.out.println("│ 4. Update Doctor             │");
            System.out.println("│ 5. Delete Doctor             │");
            System.out.println("│ 0. Back to Main Menu         │");
            System.out.println("└──────────────────────────────┘");
            System.out.print("Choice: ");
            int choice = readInt();
            switch (choice) {
                case 1 -> addDoctor();
                case 2 -> viewAll();
                case 3 -> searchBySpec();
                case 4 -> updateDoctor();
                case 5 -> deleteDoctor();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addDoctor() {
        System.out.println("\n── Add New Doctor ──");
        Doctor d = new Doctor();
        System.out.print("Name           : "); d.setName(sc.nextLine().trim());
        System.out.print("Specialization : "); d.setSpecialization(sc.nextLine().trim());
        System.out.print("Phone          : "); d.setPhone(sc.nextLine().trim());
        System.out.print("Email          : "); d.setEmail(sc.nextLine().trim());
        System.out.print("Salary         : ");
        try { d.setSalary(Double.parseDouble(sc.nextLine().trim())); }
        catch (NumberFormatException e) { d.setSalary(0); }
        System.out.println(service.addDoctor(d));
    }

    private void viewAll() {
        List<Doctor> list = service.getAllDoctors();
        if (list.isEmpty()) { System.out.println("No doctors found."); return; }
        printHeader();
        list.forEach(d -> System.out.println(d));
        System.out.println("Total: " + list.size() + " doctor(s).");
    }

    private void searchBySpec() {
        System.out.print("Enter specialization keyword: ");
        String keyword = sc.nextLine().trim();
        List<Doctor> list = service.searchBySpecialization(keyword);
        if (list.isEmpty()) { System.out.println("No results."); return; }
        printHeader();
        list.forEach(d -> System.out.println(d));
    }

    private void updateDoctor() {
        System.out.print("Enter Doctor ID to update: ");
        int id = readInt();
        Doctor existing = service.getById(id);
        if (existing == null) { System.out.println("Doctor not found."); return; }
        System.out.println("Current: " + existing);
        System.out.println("(Press Enter to keep current value)");
        Doctor d = new Doctor();
        d.setId(id);

        System.out.print("Name [" + existing.getName() + "]: ");
        String name = sc.nextLine().trim();
        d.setName(name.isBlank() ? existing.getName() : name);

        System.out.print("Specialization [" + existing.getSpecialization() + "]: ");
        String spec = sc.nextLine().trim();
        d.setSpecialization(spec.isBlank() ? existing.getSpecialization() : spec);

        System.out.print("Phone [" + existing.getPhone() + "]: ");
        String phone = sc.nextLine().trim();
        d.setPhone(phone.isBlank() ? existing.getPhone() : phone);

        System.out.print("Email [" + existing.getEmail() + "]: ");
        String email = sc.nextLine().trim();
        d.setEmail(email.isBlank() ? existing.getEmail() : email);

        System.out.print("Salary [" + existing.getSalary() + "]: ");
        String salStr = sc.nextLine().trim();
        try { d.setSalary(salStr.isBlank() ? existing.getSalary() : Double.parseDouble(salStr)); }
        catch (NumberFormatException e) { d.setSalary(existing.getSalary()); }

        System.out.println(service.updateDoctor(d));
    }

    private void deleteDoctor() {
        System.out.print("Enter Doctor ID to delete: ");
        int id = readInt();
        System.out.print("Are you sure? (yes/no): ");
        if (sc.nextLine().trim().equalsIgnoreCase("yes")) {
            System.out.println(service.deleteDoctor(id));
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void printHeader() {
        System.out.println("──────────────────────────────────────────────────────────────────────────────────────────");
        System.out.printf("%-8s %-24s %-17s %-14s %-27s %s%n",
                "ID", "Name", "Specialization", "Phone", "Email", "Salary");
        System.out.println("──────────────────────────────────────────────────────────────────────────────────────────");
    }

    private int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
