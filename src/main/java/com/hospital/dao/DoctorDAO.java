package com.hospital.dao;

import com.hospital.db.DBConnection;
import com.hospital.model.Doctor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    private Connection conn() { return DBConnection.getConnection(); }

    public boolean addDoctor(Doctor d) {
        String sql = "INSERT INTO doctor (name, specialization, phone, email, salary) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getEmail());
            ps.setDouble(5, d.getSalary());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DoctorDAO] addDoctor error: " + e.getMessage());
            return false;
        }
    }

    public List<Doctor> getAllDoctors() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctor ORDER BY id";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.err.println("[DoctorDAO] getAllDoctors error: " + e.getMessage());
        }
        return list;
    }

    public Doctor getDoctorById(int id) {
        String sql = "SELECT * FROM doctor WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            System.err.println("[DoctorDAO] getDoctorById error: " + e.getMessage());
        }
        return null;
    }

    public List<Doctor> searchBySpecialization(String keyword) {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctor WHERE specialization LIKE ? ORDER BY name";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[DoctorDAO] searchBySpecialization error: " + e.getMessage());
        }
        return list;
    }

    public boolean updateDoctor(Doctor d) {
        String sql = "UPDATE doctor SET name=?,specialization=?,phone=?,email=?,salary=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getEmail());
            ps.setDouble(5, d.getSalary());
            ps.setInt   (6, d.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DoctorDAO] updateDoctor error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteDoctor(int id) {
        String sql = "DELETE FROM doctor WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DoctorDAO] deleteDoctor error: " + e.getMessage());
            return false;
        }
    }

    private Doctor map(ResultSet rs) throws SQLException {
        return new Doctor(
            rs.getInt   ("id"),
            rs.getString("name"),
            rs.getString("specialization"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getDouble("salary")
        );
    }
}
