package com.hospital.model;

public class Doctor {
    private int    id;
    private String name;
    private String specialization;
    private String phone;
    private String email;
    private double salary;

    public Doctor() {}

    public Doctor(int id, String name, String specialization,
                  String phone, String email, double salary) {
        this.id             = id;
        this.name           = name;
        this.specialization = specialization;
        this.phone          = phone;
        this.email          = email;
        this.salary         = salary;
    }

    // Getters
    public int    getId()             { return id; }
    public String getName()           { return name; }
    public String getSpecialization() { return specialization; }
    public String getPhone()          { return phone; }
    public String getEmail()          { return email; }
    public double getSalary()         { return salary; }

    // Setters
    public void setId(int id)                       { this.id = id; }
    public void setName(String name)                { this.name = name; }
    public void setSpecialization(String s)         { this.specialization = s; }
    public void setPhone(String phone)              { this.phone = phone; }
    public void setEmail(String email)              { this.email = email; }
    public void setSalary(double salary)            { this.salary = salary; }

    @Override
    public String toString() {
        return String.format("ID:%-4d | %-22s | %-15s | %-12s | %-25s | %.2f",
                id, name, specialization, phone, email, salary);
    }
}
