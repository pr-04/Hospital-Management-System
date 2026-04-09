package com.hospital.ui;

import com.hospital.model.Bill;
import com.hospital.service.BillingService;
import com.hospital.service.PatientService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class BillingUI {

    private final BillingService service = new BillingService();
    private final PatientService pSvc    = new PatientService();
    private final Scanner sc;

    public BillingUI(Scanner sc) { this.sc = sc; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n┌──────────────────────────────┐");
            System.out.println("│        BILLING  MENU         │");
            System.out.println("├──────────────────────────────┤");
            System.out.println("│ 1. Create Bill               │");
            System.out.println("│ 2. View All Bills            │");
            System.out.println("│ 3. View Unpaid Bills         │");
            System.out.println("│ 4. View Bill by ID           │");
            System.out.println("│ 5. Mark Bill as Paid         │");
            System.out.println("│ 6. Delete Bill               │");
            System.out.println("│ 0. Back                      │");
            System.out.println("└──────────────────────────────┘");
            System.out.print("Choice: ");
            int choice = readInt();
            switch (choice) {
                case 1 -> createBill();
                case 2 -> viewAll();
                case 3 -> viewUnpaid();
                case 4 -> viewById();
                case 5 -> markPaid();
                case 6 -> deleteBill();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void createBill() {
        System.out.println("\n── Create New Bill ──");
        System.out.println("── Patients ──");
        pSvc.getAllPatients().forEach(p -> System.out.println("  " + p.getId() + ". " + p.getName()));
        System.out.print("Patient ID       : "); int pid = readInt();
        System.out.print("Appointment ID (0 if none): "); int aid = readInt();
        System.out.print("Total Amount (₹) : "); double amount = readDouble();
        System.out.print("Bill Date [" + LocalDate.now() + "] (Enter to use today): ");
        String date = sc.nextLine().trim();
        if (date.isBlank()) date = LocalDate.now().toString();

        Bill b = new Bill(0, pid, aid, amount, false, date);
        System.out.println(service.addBill(b));
    }

    private void viewAll() {
        List<Bill> list = service.getAllBills();
        if (list.isEmpty()) { System.out.println("No bills found."); return; }
        printHeader();
        list.forEach(b -> System.out.println(b));
        double total = list.stream().mapToDouble(Bill::getTotalAmount).sum();
        System.out.printf("Total revenue recorded: ₹%.2f%n", total);
    }

    private void viewUnpaid() {
        List<Bill> list = service.getUnpaidBills();
        if (list.isEmpty()) { System.out.println("No unpaid bills. "); return; }
        printHeader();
        list.forEach(b -> System.out.println(b));
        double due = list.stream().mapToDouble(Bill::getTotalAmount).sum();
        System.out.printf("Total due: ₹%.2f%n", due);
    }

    private void viewById() {
        System.out.print("Bill ID: "); int id = readInt();
        Bill b = service.getById(id);
        if (b == null) { System.out.println("Not found."); return; }
        printHeader();
        System.out.println(b);
    }

    private void markPaid() {
        System.out.print("Bill ID to mark as paid: "); int id = readInt();
        System.out.println(service.markAsPaid(id));
    }

    private void deleteBill() {
        System.out.print("Bill ID to delete: "); int id = readInt();
        System.out.print("Are you sure? (yes/no): ");
        if (sc.nextLine().trim().equalsIgnoreCase("yes"))
            System.out.println(service.deleteBill(id));
        else System.out.println("Cancelled.");
    }

    private void printHeader() {
        System.out.println("────────────────────────────────────────────────────────────────────────────────");
        System.out.printf("%-6s %-22s %-8s %-12s %-10s %s%n",
                "ID", "Patient", "ApptID", "Amount(₹)", "Status", "Date");
        System.out.println("────────────────────────────────────────────────────────────────────────────────");
    }

    private int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private double readDouble() {
        try { return Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return 0.0; }
    }
}
