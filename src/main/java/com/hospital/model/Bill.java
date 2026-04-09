package com.hospital.model;

public class Bill {
    private int    id;
    private int    patientId;
    private int    appointmentId;  // 0 if no appointment linked
    private double totalAmount;
    private boolean paid;
    private String  billDate;      // "YYYY-MM-DD"

    // Extra for display
    private String patientName;

    public Bill() {}

    public Bill(int id, int patientId, int appointmentId,
                double totalAmount, boolean paid, String billDate) {
        this.id            = id;
        this.patientId     = patientId;
        this.appointmentId = appointmentId;
        this.totalAmount   = totalAmount;
        this.paid          = paid;
        this.billDate      = billDate;
    }

    // Getters
    public int     getId()            { return id; }
    public int     getPatientId()     { return patientId; }
    public int     getAppointmentId() { return appointmentId; }
    public double  getTotalAmount()   { return totalAmount; }
    public boolean isPaid()           { return paid; }
    public String  getBillDate()      { return billDate; }
    public String  getPatientName()   { return patientName; }

    // Setters
    public void setId(int id)                    { this.id = id; }
    public void setPatientId(int pid)            { this.patientId = pid; }
    public void setAppointmentId(int aid)        { this.appointmentId = aid; }
    public void setTotalAmount(double amount)    { this.totalAmount = amount; }
    public void setPaid(boolean paid)            { this.paid = paid; }
    public void setBillDate(String date)         { this.billDate = date; }
    public void setPatientName(String name)      { this.patientName = name; }

    @Override
    public String toString() {
        String p = (patientName != null) ? patientName : String.valueOf(patientId);
        return String.format("ID:%-4d | %-20s | Appt:%-4s | Amount:%-10.2f | %-10s | %s",
                id, p, appointmentId > 0 ? appointmentId : "N/A",
                totalAmount, paid ? "PAID" : "UNPAID", billDate);
    }
}
