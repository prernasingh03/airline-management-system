package com.airline.dao;

import com.airline.db.DatabaseConnection;
import com.airline.model.Passenger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PassengerDao {
    private static final String COLUMNS = "id, user_id, full_name, email, phone, passport_number";

    public void create(Passenger passenger) throws SQLException {
        String sql = "INSERT INTO passengers (user_id, full_name, email, phone, passport_number) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, passenger.userId());
            ps.setString(2, passenger.fullName());
            ps.setString(3, passenger.email());
            ps.setString(4, passenger.phone());
            ps.setString(5, passenger.passportNumber());
            ps.executeUpdate();
        }
    }

    public List<Passenger> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM passengers ORDER BY full_name";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return readPassengers(ps);
        }
    }

    public List<Passenger> findByUser(int userId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM passengers WHERE user_id = ? ORDER BY full_name";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return readPassengers(ps);
        }
    }

    public Optional<Passenger> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM passengers WHERE id = ?";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return readPassengers(ps).stream().findFirst();
        }
    }

    public boolean update(Passenger passenger) throws SQLException {
        String sql = "UPDATE passengers SET full_name = ?, email = ?, phone = ?, passport_number = ? "
                + "WHERE id = ?";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passenger.fullName());
            ps.setString(2, passenger.email());
            ps.setString(3, passenger.phone());
            ps.setString(4, passenger.passportNumber());
            ps.setInt(5, passenger.id());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM passengers WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Passenger> readPassengers(PreparedStatement ps) throws SQLException {
        List<Passenger> passengers = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                passengers.add(new Passenger(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("passport_number")));
            }
        }
        return passengers;
    }
}
