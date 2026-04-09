package com.hospital.service;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;

import java.util.List;

public class DoctorService {

    private final DoctorDAO dao = new DoctorDAO();

    public String addDoctor(Doctor d) {
        if (d.getName() == null || d.getName().isBlank())           return "Name is required.";
        if (d.getSpecialization() == null || d.getSpecialization().isBlank()) return "Specialization is required.";
        if (d.getPhone() == null || !d.getPhone().matches("\\d{7,15}"))       return "Phone must be 7-15 digits.";
        if (d.getSalary() < 0)                                                return "Salary cannot be negative.";
        return dao.addDoctor(d) ? "Doctor added successfully." : "Failed to add doctor.";
    }

    public List<Doctor> getAllDoctors() { return dao.getAllDoctors(); }

    public Doctor getById(int id) { return dao.getDoctorById(id); }

    public List<Doctor> searchBySpecialization(String keyword) { return dao.searchBySpecialization(keyword); }

    public String updateDoctor(Doctor d) {
        if (d.getName() == null || d.getName().isBlank()) return "Name is required.";
        return dao.updateDoctor(d) ? "Doctor updated successfully." : "Update failed (ID not found?).";
    }

    public String deleteDoctor(int id) {
        return dao.deleteDoctor(id) ? "Doctor deleted." : "Delete failed (ID not found?).";
    }
}
