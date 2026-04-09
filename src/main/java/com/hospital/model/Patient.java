package com.hospital.model;

public class Patient {
    private int    id;
    private String name;
    private int    age;
    private String gender;
    private String phone;
    private String address;
    private String bloodGroup;

    public Patient() {}

    public Patient(int id, String name, int age, String gender,
                   String phone, String address, String bloodGroup) {
        this.id         = id;
        this.name       = name;
        this.age        = age;
        this.gender     = gender;
        this.phone      = phone;
        this.address    = address;
        this.bloodGroup = bloodGroup;
    }

    // Getters
    public int    getId()         { return id; }
    public String getName()       { return name; }
    public int    getAge()        { return age; }
    public String getGender()     { return gender; }
    public String getPhone()      { return phone; }
    public String getAddress()    { return address; }
    public String getBloodGroup() { return bloodGroup; }

    // Setters
    public void setId(int id)                 { this.id = id; }
    public void setName(String name)          { this.name = name; }
    public void setAge(int age)               { this.age = age; }
    public void setGender(String gender)      { this.gender = gender; }
    public void setPhone(String phone)        { this.phone = phone; }
    public void setAddress(String address)    { this.address = address; }
    public void setBloodGroup(String bg)      { this.bloodGroup = bg; }

    @Override
    public String toString() {
        return String.format("ID:%-4d | %-20s | Age:%-3d | %-6s | %-12s | %-20s | %s",
                id, name, age, gender, phone, address, bloodGroup);
    }
}
