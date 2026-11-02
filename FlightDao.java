package com.airline.dao;

import com.airline.db.DatabaseConnection;
import com.airline.model.Flight;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FlightDao {
    private static final String COLUMNS = "id, flight_number, origin, destination, departure_time, "
            + "arrival_time, total_seats, available_seats, price";

    public void create(Flight flight) throws SQLException {
        String sql = "INSERT INTO flights (flight_number, origin, destination, departure_time, "
                + "arrival_time, total_seats, available_seats, price) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, flight.flightNumber());
            ps.setString(2, flight.origin());
            ps.setString(3, flight.destination());
            ps.setTimestamp(4, Timestamp.valueOf(flight.departureTime()));
            ps.setTimestamp(5, Timestamp.valueOf(flight.arrivalTime()));
            ps.setInt(6, flight.totalSeats());
            ps.setInt(7, flight.totalSeats());
            ps.setBigDecimal(8, flight.price());
            ps.executeUpdate();
        }
    }

    public List<Flight> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM flights ORDER BY departure_time";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return readFlights(ps);
        }
    }

    /** Finds flights that have not departed yet. Blank search terms match every city. */
    public List<Flight> searchUpcoming(String origin, String destination) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM flights "
                + "WHERE origin LIKE ? AND destination LIKE ? AND departure_time > ? "
                + "ORDER BY departure_time";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + origin + "%");
            ps.setString(2, "%" + destination + "%");
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            return readFlights(ps);
        }
    }

    public Optional<Flight> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM flights WHERE id = ?";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return readFlights(ps).stream().findFirst();
        }
    }

    /**
     * Updates a flight and keeps the number of booked seats unchanged.
     * Returns false if the flight does not exist or the new capacity is below the seats already booked.
     * available_seats is set first because MySQL applies assignments from left to right.
     */
    public boolean update(Flight flight) throws SQLException {
        String sql = "UPDATE flights SET flight_number = ?, origin = ?, destination = ?, "
                + "departure_time = ?, arrival_time = ?, price = ?, "
                + "available_seats = ? - (total_seats - available_seats), total_seats = ? "
                + "WHERE id = ? AND total_seats - available_seats <= ?";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, flight.flightNumber());
            ps.setString(2, flight.origin());
            ps.setString(3, flight.destination());
            ps.setTimestamp(4, Timestamp.valueOf(flight.departureTime()));
            ps.setTimestamp(5, Timestamp.valueOf(flight.arrivalTime()));
            ps.setBigDecimal(6, flight.price());
            ps.setInt(7, flight.totalSeats());
            ps.setInt(8, flight.totalSeats());
            ps.setInt(9, flight.id());
            ps.setInt(10, flight.totalSeats());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM flights WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Flight> readFlights(PreparedStatement ps) throws SQLException {
        List<Flight> flights = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                flights.add(new Flight(
                        rs.getInt("id"),
                        rs.getString("flight_number"),
                        rs.getString("origin"),
                        rs.getString("destination"),
                        rs.getTimestamp("departure_time").toLocalDateTime(),
                        rs.getTimestamp("arrival_time").toLocalDateTime(),
                        rs.getInt("total_seats"),
                        rs.getInt("available_seats"),
                        rs.getBigDecimal("price")));
            }
        }
        return flights;
    }
}
