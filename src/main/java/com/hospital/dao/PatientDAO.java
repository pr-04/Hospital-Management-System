package com.hospital.dao;

import com.hospital.db.DBConnection;
import com.hospital.model.Patient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    private Connection conn() { return DBConnection.getConnection(); }

    // ── Create ────────────────────────────────────────────────
    public boolean addPatient(Patient p) {
        String sql = "INSERT INTO patient (name, age, gender, phone, address, blood_group) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt   (2, p.getAge());
            ps.setString(3, p.getGender());
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getAddress());
            ps.setString(6, p.getBloodGroup());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PatientDAO] addPatient error: " + e.getMessage());
            return false;
        }
    }

    // ── Read All ──────────────────────────────────────────────
    public List<Patient> getAllPatients() {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patient ORDER BY id";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.err.println("[PatientDAO] getAllPatients error: " + e.getMessage());
        }
        return list;
    }

    // ── Read By ID ────────────────────────────────────────────
    public Patient getPatientById(int id) {
        String sql = "SELECT * FROM patient WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            System.err.println("[PatientDAO] getPatientById error: " + e.getMessage());
        }
        return null;
    }

    // ── Search by name ────────────────────────────────────────
    public List<Patient> searchByName(String keyword) {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patient WHERE name LIKE ? ORDER BY name";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[PatientDAO] searchByName error: " + e.getMessage());
        }
        return list;
    }

    // ── Update ────────────────────────────────────────────────
    public boolean updatePatient(Patient p) {
        String sql = "UPDATE patient SET name=?,age=?,gender=?,phone=?,address=?,blood_group=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt   (2, p.getAge());
            ps.setString(3, p.getGender());
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getAddress());
            ps.setString(6, p.getBloodGroup());
            ps.setInt   (7, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PatientDAO] updatePatient error: " + e.getMessage());
            return false;
        }
    }

    // ── Delete ────────────────────────────────────────────────
    public boolean deletePatient(int id) {
        String sql = "DELETE FROM patient WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PatientDAO] deletePatient error: " + e.getMessage());
            return false;
        }
    }

    // ── Helper mapper ─────────────────────────────────────────
    private Patient map(ResultSet rs) throws SQLException {
        return new Patient(
            rs.getInt   ("id"),
            rs.getString("name"),
            rs.getInt   ("age"),
            rs.getString("gender"),
            rs.getString("phone"),
            rs.getString("address"),
            rs.getString("blood_group")
        );
    }
}
