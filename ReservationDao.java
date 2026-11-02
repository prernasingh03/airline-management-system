package com.airline.dao;

import com.airline.db.DatabaseConnection;
import com.airline.model.Reservation;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reservation queries. Methods that take a Connection run inside a transaction
 * controlled by BookingService.
 */
public class ReservationDao {
    private static final String SELECT = "SELECT r.id, r.pnr, f.flight_number, f.origin, f.destination, "
            + "f.departure_time, p.full_name, r.seat_number, r.status "
            + "FROM reservations r "
            + "JOIN flights f ON r.flight_id = f.id "
            + "JOIN passengers p ON r.passenger_id = p.id ";

    public List<Reservation> findAll() throws SQLException {
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(SELECT + "ORDER BY r.booked_at DESC, r.id DESC")) {
            return readReservations(ps);
        }
    }

    public List<Reservation> findByUser(int userId) throws SQLException {
        String sql = SELECT + "WHERE r.booked_by = ? ORDER BY r.booked_at DESC, r.id DESC";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return readReservations(ps);
        }
    }

    /** Takes one seat, but only if a seat is left and the flight has not departed. */
    public boolean takeSeat(Connection conn, int flightId) throws SQLException {
        String sql = "UPDATE flights SET available_seats = available_seats - 1 "
                + "WHERE id = ? AND available_seats > 0 AND departure_time > ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            return ps.executeUpdate() == 1;
        }
    }

    public void releaseSeat(Connection conn, int reservationId) throws SQLException {
        String sql = "UPDATE flights SET available_seats = available_seats + 1 "
                + "WHERE id = (SELECT flight_id FROM reservations WHERE id = ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ps.executeUpdate();
        }
    }

    public boolean passengerHasBooking(Connection conn, int flightId, int passengerId) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM reservations "
                + "WHERE flight_id = ? AND passenger_id = ? AND status = 'CONFIRMED'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ps.setInt(2, passengerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("total") > 0;
            }
        }
    }

    /** Returns the lowest seat number that is not currently taken. */
    public int lowestFreeSeat(Connection conn, int flightId) throws SQLException {
        String sql = "SELECT seat_number FROM reservations WHERE flight_id = ? AND seat_number IS NOT NULL";
        Set<Integer> taken = new HashSet<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    taken.add(rs.getInt("seat_number"));
                }
            }
        }
        int seat = 1;
        while (taken.contains(seat)) {
            seat++;
        }
        return seat;
    }

    public void insert(Connection conn, String pnr, int flightId, int passengerId, int bookedBy, int seat)
            throws SQLException {
        String sql = "INSERT INTO reservations (pnr, flight_id, passenger_id, booked_by, seat_number) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            ps.setInt(2, flightId);
            ps.setInt(3, passengerId);
            ps.setInt(4, bookedBy);
            ps.setInt(5, seat);
            ps.executeUpdate();
        }
    }

    /**
     * Marks a confirmed reservation as cancelled and frees its seat number.
     * When ownerId is not null, only that user's reservation can be cancelled.
     */
    public boolean markCancelled(Connection conn, int reservationId, Integer ownerId) throws SQLException {
        String sql = "UPDATE reservations SET status = 'CANCELLED', seat_number = NULL "
                + "WHERE id = ? AND status = 'CONFIRMED'";
        if (ownerId != null) {
            sql += " AND booked_by = ?";
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            if (ownerId != null) {
                ps.setInt(2, ownerId);
            }
            return ps.executeUpdate() == 1;
        }
    }

    /** Moves a confirmed reservation to another seat that exists on its flight. */
    public boolean changeSeat(int reservationId, int newSeat) throws SQLException {
        String sql = "UPDATE reservations SET seat_number = ? "
                + "WHERE id = ? AND status = 'CONFIRMED' AND ? <= "
                + "(SELECT total_seats FROM flights WHERE id = reservations.flight_id)";
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newSeat);
            ps.setInt(2, reservationId);
            ps.setInt(3, newSeat);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Reservation> readReservations(PreparedStatement ps) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int seat = rs.getInt("seat_number");
                boolean noSeat = rs.wasNull();
                reservations.add(new Reservation(
                        rs.getInt("id"),
                        rs.getString("pnr"),
                        rs.getString("flight_number"),
                        rs.getString("origin"),
                        rs.getString("destination"),
                        rs.getTimestamp("departure_time").toLocalDateTime(),
                        rs.getString("full_name"),
                        noSeat ? null : seat,
                        rs.getString("status")));
            }
        }
        return reservations;
    }
}
