package com.airline.dao;

import com.airline.db.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDao {

    /** A user row together with the stored password hash. Used only while logging in. */
    public record StoredUser(int id, String username, String role, String passwordHash) {
    }

    public Optional<StoredUser> findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, role, password_hash FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new StoredUser(rs.getInt("id"), rs.getString("username"),
                        rs.getString("role"), rs.getString("password_hash")));
            }
        }
    }

    public boolean adminExists() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM users WHERE role = 'ADMIN'";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt("total") > 0;
        }
    }

    public void create(String username, String passwordHash, String role) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, role);
            ps.executeUpdate();
        }
    }
}
