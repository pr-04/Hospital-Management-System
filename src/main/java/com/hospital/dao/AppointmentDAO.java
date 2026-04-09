package com.hospital.dao;

import com.hospital.db.DBConnection;
import com.hospital.model.Appointment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    private Connection conn() { return DBConnection.getConnection(); }

    public boolean addAppointment(Appointment a) {
        String sql = "INSERT INTO appointment (patient_id, doctor_id, appt_date, appt_time, status, notes) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt   (1, a.getPatientId());
            ps.setInt   (2, a.getDoctorId());
            ps.setString(3, a.getDate());
            ps.setString(4, a.getTime());
            ps.setString(5, a.getStatus());
            ps.setString(6, a.getNotes());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AppointmentDAO] addAppointment error: " + e.getMessage());
            return false;
        }
    }

    /** Returns all appointments with joined patient/doctor names. */
    public List<Appointment> getAllAppointments() {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, p.name AS pname, d.name AS dname " +
                     "FROM appointment a " +
                     "JOIN patient p ON a.patient_id = p.id " +
                     "JOIN doctor  d ON a.doctor_id  = d.id " +
                     "ORDER BY a.appt_date, a.appt_time";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapJoined(rs));
        } catch (SQLException e) {
            System.err.println("[AppointmentDAO] getAllAppointments error: " + e.getMessage());
        }
        return list;
    }

    public Appointment getAppointmentById(int id) {
        String sql = "SELECT a.*, p.name AS pname, d.name AS dname " +
                     "FROM appointment a " +
                     "JOIN patient p ON a.patient_id = p.id " +
                     "JOIN doctor  d ON a.doctor_id  = d.id " +
                     "WHERE a.id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapJoined(rs);
            }
        } catch (SQLException e) {
            System.err.println("[AppointmentDAO] getById error: " + e.getMessage());
        }
        return null;
    }

    /** Check for conflicting appointment: same doctor, date, time. */
    public boolean isConflicting(int doctorId, String date, String time, int excludeId) {
        String sql = "SELECT COUNT(*) FROM appointment WHERE doctor_id=? AND appt_date=? AND appt_time=? AND id<>? AND status='Scheduled'";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt   (1, doctorId);
            ps.setString(2, date);
            ps.setString(3, time);
            ps.setInt   (4, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("[AppointmentDAO] isConflicting error: " + e.getMessage());
        }
        return false;
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE appointment SET status=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt   (2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AppointmentDAO] updateStatus error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateAppointment(Appointment a) {
        String sql = "UPDATE appointment SET patient_id=?,doctor_id=?,appt_date=?,appt_time=?,status=?,notes=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt   (1, a.getPatientId());
            ps.setInt   (2, a.getDoctorId());
            ps.setString(3, a.getDate());
            ps.setString(4, a.getTime());
            ps.setString(5, a.getStatus());
            ps.setString(6, a.getNotes());
            ps.setInt   (7, a.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AppointmentDAO] updateAppointment error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteAppointment(int id) {
        String sql = "DELETE FROM appointment WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AppointmentDAO] deleteAppointment error: " + e.getMessage());
            return false;
        }
    }

    private Appointment mapJoined(ResultSet rs) throws SQLException {
        Appointment a = new Appointment(
            rs.getInt   ("id"),
            rs.getInt   ("patient_id"),
            rs.getInt   ("doctor_id"),
            rs.getString("appt_date"),
            rs.getString("appt_time"),
            rs.getString("status"),
            rs.getString("notes")
        );
        a.setPatientName(rs.getString("pname"));
        a.setDoctorName (rs.getString("dname"));
        return a;
    }
}
