package com.hospital.model;

public class Appointment {
    private int    id;
    private int    patientId;
    private int    doctorId;
    private String date;   // "YYYY-MM-DD"
    private String time;   // "HH:MM"
    private String status; // Scheduled / Completed / Cancelled
    private String notes;

    // Extra fields for display (joined queries)
    private String patientName;
    private String doctorName;

    public Appointment() {}

    public Appointment(int id, int patientId, int doctorId,
                       String date, String time, String status, String notes) {
        this.id        = id;
        this.patientId = patientId;
        this.doctorId  = doctorId;
        this.date      = date;
        this.time      = time;
        this.status    = status;
        this.notes     = notes;
    }

    // Getters
    public int    getId()          { return id; }
    public int    getPatientId()   { return patientId; }
    public int    getDoctorId()    { return doctorId; }
    public String getDate()        { return date; }
    public String getTime()        { return time; }
    public String getStatus()      { return status; }
    public String getNotes()       { return notes; }
    public String getPatientName() { return patientName; }
    public String getDoctorName()  { return doctorName; }

    // Setters
    public void setId(int id)                 { this.id = id; }
    public void setPatientId(int pid)         { this.patientId = pid; }
    public void setDoctorId(int did)          { this.doctorId = did; }
    public void setDate(String date)          { this.date = date; }
    public void setTime(String time)          { this.time = time; }
    public void setStatus(String status)      { this.status = status; }
    public void setNotes(String notes)        { this.notes = notes; }
    public void setPatientName(String n)      { this.patientName = n; }
    public void setDoctorName(String n)       { this.doctorName = n; }

    @Override
    public String toString() {
        String p = (patientName != null) ? patientName : String.valueOf(patientId);
        String d = (doctorName  != null) ? doctorName  : String.valueOf(doctorId);
        return String.format("ID:%-4d | %-20s | %-20s | %s %s | %-12s | %s",
                id, p, d, date, time, status, (notes != null ? notes : ""));
    }
}
