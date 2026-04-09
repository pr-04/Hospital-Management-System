package com.hospital.ui;

import com.hospital.model.Patient;
import com.hospital.service.PatientService;

import java.util.List;
import java.util.Scanner;

public class PatientUI {

    private final PatientService service = new PatientService();
    private final Scanner sc;

    public PatientUI(Scanner sc) { this.sc = sc; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n┌─────────────────────────────┐");
            System.out.println("│       PATIENT  MENU         │");
            System.out.println("├─────────────────────────────┤");
            System.out.println("│ 1. Add Patient              │");
            System.out.println("│ 2. View All Patients        │");
            System.out.println("│ 3. Search by Name           │");
            System.out.println("│ 4. Update Patient           │");
            System.out.println("│ 5. Delete Patient           │");
            System.out.println("│ 0. Back to Main Menu        │");
            System.out.println("└─────────────────────────────┘");
            System.out.print("Choice: ");
            int choice = readInt();
            switch (choice) {
                case 1 -> addPatient();
                case 2 -> viewAll();
                case 3 -> searchByName();
                case 4 -> updatePatient();
                case 5 -> deletePatient();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addPatient() {
        System.out.println("\n── Add New Patient ──");
        Patient p = new Patient();
        System.out.print("Name       : "); p.setName(sc.nextLine().trim());
        System.out.print("Age        : "); p.setAge(readInt());
        System.out.print("Gender (Male/Female/Other): "); p.setGender(sc.nextLine().trim());
        System.out.print("Phone      : "); p.setPhone(sc.nextLine().trim());
        System.out.print("Address    : "); p.setAddress(sc.nextLine().trim());
        System.out.print("Blood Group: "); p.setBloodGroup(sc.nextLine().trim());
        System.out.println(service.addPatient(p));
    }

    private void viewAll() {
        List<Patient> list = service.getAllPatients();
        if (list.isEmpty()) { System.out.println("No patients found."); return; }
        printHeader();
        list.forEach(p -> System.out.println(p));
        System.out.println("Total: " + list.size() + " patient(s).");
    }

    private void searchByName() {
        System.out.print("Enter name keyword: ");
        String keyword = sc.nextLine().trim();
        List<Patient> list = service.searchByName(keyword);
        if (list.isEmpty()) { System.out.println("No results."); return; }
        printHeader();
        list.forEach(p -> System.out.println(p));
    }

    private void updatePatient() {
        System.out.print("Enter Patient ID to update: ");
        int id = readInt();
        Patient existing = service.getById(id);
        if (existing == null) { System.out.println("Patient not found."); return; }
        System.out.println("Current: " + existing);
        System.out.println("(Press Enter to keep current value)");
        Patient p = new Patient();
        p.setId(id);
        System.out.print("Name [" + existing.getName() + "]: ");
        String name = sc.nextLine().trim();
        p.setName(name.isBlank() ? existing.getName() : name);

        System.out.print("Age [" + existing.getAge() + "]: ");
        String ageStr = sc.nextLine().trim();
        p.setAge(ageStr.isBlank() ? existing.getAge() : Integer.parseInt(ageStr));

        System.out.print("Gender [" + existing.getGender() + "]: ");
        String gender = sc.nextLine().trim();
        p.setGender(gender.isBlank() ? existing.getGender() : gender);

        System.out.print("Phone [" + existing.getPhone() + "]: ");
        String phone = sc.nextLine().trim();
        p.setPhone(phone.isBlank() ? existing.getPhone() : phone);

        System.out.print("Address [" + existing.getAddress() + "]: ");
        String addr = sc.nextLine().trim();
        p.setAddress(addr.isBlank() ? existing.getAddress() : addr);

        System.out.print("Blood Group [" + existing.getBloodGroup() + "]: ");
        String bg = sc.nextLine().trim();
        p.setBloodGroup(bg.isBlank() ? existing.getBloodGroup() : bg);

        System.out.println(service.updatePatient(p));
    }

    private void deletePatient() {
        System.out.print("Enter Patient ID to delete: ");
        int id = readInt();
        System.out.print("Are you sure? (yes/no): ");
        if (sc.nextLine().trim().equalsIgnoreCase("yes")) {
            System.out.println(service.deletePatient(id));
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void printHeader() {
        System.out.println("──────────────────────────────────────────────────────────────────────────────────");
        System.out.printf("%-8s %-22s %-5s %-8s %-14s %-22s %s%n",
                "ID", "Name", "Age", "Gender", "Phone", "Address", "Blood");
        System.out.println("──────────────────────────────────────────────────────────────────────────────────");
    }

    private int readInt() {
        try { int v = Integer.parseInt(sc.nextLine().trim()); return v; }
        catch (NumberFormatException e) { return -1; }
    }
}
