package com.hospital.service;

import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Appointment;

import java.util.List;

public class AppointmentService {

    private final AppointmentDAO dao = new AppointmentDAO();

    public String addAppointment(Appointment a) {
        if (a.getDate() == null || !a.getDate().matches("\\d{4}-\\d{2}-\\d{2}"))
            return "Date must be YYYY-MM-DD.";
        if (a.getTime() == null || !a.getTime().matches("\\d{2}:\\d{2}"))
            return "Time must be HH:MM.";
        if (dao.isConflicting(a.getDoctorId(), a.getDate(), a.getTime(), 0))
            return "Doctor already has a scheduled appointment at that date/time.";
        return dao.addAppointment(a) ? "Appointment scheduled." : "Failed to schedule appointment.";
    }

    public List<Appointment> getAllAppointments() { return dao.getAllAppointments(); }

    public Appointment getById(int id) { return dao.getAppointmentById(id); }

    public String updateStatus(int id, String status) {
        if (!List.of("Scheduled","Completed","Cancelled").contains(status))
            return "Status must be Scheduled/Completed/Cancelled.";
        return dao.updateStatus(id, status) ? "Status updated." : "Update failed.";
    }

    public String updateAppointment(Appointment a) {
        if (a.getDate() == null || !a.getDate().matches("\\d{4}-\\d{2}-\\d{2}"))
            return "Date must be YYYY-MM-DD.";
        if (a.getTime() == null || !a.getTime().matches("\\d{2}:\\d{2}"))
            return "Time must be HH:MM.";
        if (dao.isConflicting(a.getDoctorId(), a.getDate(), a.getTime(), a.getId()))
            return "Doctor already has a scheduled appointment at that date/time.";
        return dao.updateAppointment(a) ? "Appointment updated." : "Update failed.";
    }

    public String deleteAppointment(int id) {
        return dao.deleteAppointment(id) ? "Appointment deleted." : "Delete failed (ID not found?).";
    }
}
