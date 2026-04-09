package com.hospital.service;

import com.hospital.dao.BillingDAO;
import com.hospital.model.Bill;

import java.time.LocalDate;
import java.util.List;

public class BillingService {

    private final BillingDAO dao = new BillingDAO();

    public String addBill(Bill b) {
        if (b.getPatientId() <= 0)    return "Valid patient ID is required.";
        if (b.getTotalAmount() < 0)   return "Amount cannot be negative.";
        if (b.getBillDate() == null || b.getBillDate().isBlank())
            b.setBillDate(LocalDate.now().toString());
        return dao.addBill(b) ? "Bill created successfully." : "Failed to create bill.";
    }

    public List<Bill> getAllBills()    { return dao.getAllBills(); }

    public Bill getById(int id)        { return dao.getBillById(id); }

    public List<Bill> getUnpaidBills() { return dao.getUnpaidBills(); }

    public String markAsPaid(int id)   {
        return dao.markAsPaid(id) ? "Bill marked as PAID." : "Failed (ID not found?).";
    }

    public String deleteBill(int id) {
        return dao.deleteBill(id) ? "Bill deleted." : "Delete failed (ID not found?).";
    }
}
