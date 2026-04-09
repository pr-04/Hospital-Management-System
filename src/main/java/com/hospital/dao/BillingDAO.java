package com.hospital.dao;

import com.hospital.db.DBConnection;
import com.hospital.model.Bill;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillingDAO {

    private Connection conn() { return DBConnection.getConnection(); }

    public boolean addBill(Bill b) {
        String sql = "INSERT INTO bill (patient_id, appointment_id, total_amount, paid, bill_date) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt   (1, b.getPatientId());
            if (b.getAppointmentId() > 0) ps.setInt(2, b.getAppointmentId());
            else                          ps.setNull(2, Types.INTEGER);
            ps.setDouble (3, b.getTotalAmount());
            ps.setBoolean(4, b.isPaid());
            ps.setString (5, b.getBillDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BillingDAO] addBill error: " + e.getMessage());
            return false;
        }
    }

    public List<Bill> getAllBills() {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT b.*, p.name AS pname FROM bill b " +
                     "JOIN patient p ON b.patient_id = p.id ORDER BY b.id";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapJoined(rs));
        } catch (SQLException e) {
            System.err.println("[BillingDAO] getAllBills error: " + e.getMessage());
        }
        return list;
    }

    public Bill getBillById(int id) {
        String sql = "SELECT b.*, p.name AS pname FROM bill b " +
                     "JOIN patient p ON b.patient_id = p.id WHERE b.id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapJoined(rs);
            }
        } catch (SQLException e) {
            System.err.println("[BillingDAO] getBillById error: " + e.getMessage());
        }
        return null;
    }

    public List<Bill> getUnpaidBills() {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT b.*, p.name AS pname FROM bill b " +
                     "JOIN patient p ON b.patient_id = p.id WHERE b.paid=0 ORDER BY b.id";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapJoined(rs));
        } catch (SQLException e) {
            System.err.println("[BillingDAO] getUnpaidBills error: " + e.getMessage());
        }
        return list;
    }

    public boolean markAsPaid(int id) {
        String sql = "UPDATE bill SET paid=1 WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BillingDAO] markAsPaid error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteBill(int id) {
        String sql = "DELETE FROM bill WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BillingDAO] deleteBill error: " + e.getMessage());
            return false;
        }
    }

    private Bill mapJoined(ResultSet rs) throws SQLException {
        Bill b = new Bill(
            rs.getInt    ("id"),
            rs.getInt    ("patient_id"),
            rs.getInt    ("appointment_id"),
            rs.getDouble ("total_amount"),
            rs.getBoolean("paid"),
            rs.getString ("bill_date")
        );
        b.setPatientName(rs.getString("pname"));
        return b;
    }
}
