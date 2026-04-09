package com.hospital.service;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;

import java.util.List;

public class PatientService {

    private final PatientDAO dao = new PatientDAO();

    public String addPatient(Patient p) {
        if (p.getName() == null || p.getName().isBlank()) return "Name is required.";
        if (p.getAge() <= 0 || p.getAge() > 150)         return "Invalid age.";
        if (p.getPhone() == null || p.getPhone().isBlank()) return "Phone is required.";
        if (!p.getPhone().matches("\\d{7,15}"))           return "Phone must be 7-15 digits.";
        if (!List.of("Male","Female","Other").contains(p.getGender())) return "Gender must be Male/Female/Other.";
        return dao.addPatient(p) ? "Patient added successfully." : "Failed to add patient.";
    }

    public List<Patient> getAllPatients() { return dao.getAllPatients(); }

    public Patient getById(int id) { return dao.getPatientById(id); }

    public List<Patient> searchByName(String keyword) { return dao.searchByName(keyword); }

    public String updatePatient(Patient p) {
        if (p.getName() == null || p.getName().isBlank()) return "Name is required.";
        if (p.getAge() <= 0 || p.getAge() > 150)         return "Invalid age.";
        if (p.getPhone() == null || p.getPhone().isBlank()) return "Phone is required.";
        return dao.updatePatient(p) ? "Patient updated successfully." : "Update failed (ID not found?).";
    }

    public String deletePatient(int id) {
        return dao.deletePatient(id) ? "Patient deleted." : "Delete failed (ID not found?).";
    }
}
