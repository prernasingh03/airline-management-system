package com.airline.dao;

import com.airline.db.DatabaseConnection;
import com.airline.model.Staff;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StaffDao {

    public void create(Staff staff) throws SQLException {
        String sql = "INSERT INTO staff (full_name, designation, email, phone) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.fullName());
            ps.setString(2, staff.designation());
            ps.setString(3, staff.email());
            ps.setString(4, staff.phone());
            ps.executeUpdate();
        }
    }

    public List<Staff> findAll() throws SQLException {
        String sql = "SELECT id, full_name, designation, email, phone FROM staff ORDER BY full_name";
        List<Staff> members = new ArrayList<>();
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                members.add(new Staff(rs.getInt("id"), rs.getString("full_name"),
                        rs.getString("designation"), rs.getString("email"), rs.getString("phone")));
            }
        }
        return members;
    }

    public boolean update(Staff staff) throws SQLException {
        String sql = "UPDATE staff SET full_name = ?, designation = ?, email = ?, phone = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.fullName());
            ps.setString(2, staff.designation());
            ps.setString(3, staff.email());
            ps.setString(4, staff.phone());
            ps.setInt(5, staff.id());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM staff WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
