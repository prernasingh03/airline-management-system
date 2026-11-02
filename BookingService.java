package com.airline.service;

import com.airline.dao.PassengerDao;
import com.airline.dao.ReservationDao;
import com.airline.db.DatabaseConnection;
import com.airline.model.Passenger;
import com.airline.model.User;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/** Booking and cancellation rules. Each operation is one all-or-nothing transaction. */
public class BookingService {
    private static final String PNR_LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int PNR_LENGTH = 6;

    private final ReservationDao reservationDao = new ReservationDao();
    private final PassengerDao passengerDao = new PassengerDao();
    private final SecureRandom random = new SecureRandom();

    /** Books a seat and returns the PNR. */
    public String book(User user, int flightId, int passengerId) throws SQLException, BookingException {
        Optional<Passenger> passenger = passengerDao.findById(passengerId);
        if (passenger.isEmpty() || (!user.isAdmin() && passenger.get().userId() != user.id())) {
            throw new BookingException("Passenger not found.");
        }

        try (Connection conn = DatabaseConnection.open()) {
            conn.setAutoCommit(false);
            try {
                // In MySQL this UPDATE locks the flight row until commit, so two
                // people booking the same flight cannot pick the same seat.
                if (!reservationDao.takeSeat(conn, flightId)) {
                    throw new BookingException("This flight is full, has departed or does not exist.");
                }
                if (reservationDao.passengerHasBooking(conn, flightId, passengerId)) {
                    throw new BookingException("This passenger is already booked on this flight.");
                }
                int seat = reservationDao.lowestFreeSeat(conn, flightId);
                String pnr = generatePnr();
                reservationDao.insert(conn, pnr, flightId, passengerId, user.id(), seat);
                conn.commit();
                return pnr;
            } catch (SQLException | BookingException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Cancels a reservation and returns its seat. Regular users can cancel only their own. */
    public boolean cancel(User user, int reservationId) throws SQLException {
        Integer ownerId = user.isAdmin() ? null : user.id();
        try (Connection conn = DatabaseConnection.open()) {
            conn.setAutoCommit(false);
            try {
                boolean cancelled = reservationDao.markCancelled(conn, reservationId, ownerId);
                if (cancelled) {
                    reservationDao.releaseSeat(conn, reservationId);
                }
                conn.commit();
                return cancelled;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private String generatePnr() {
        StringBuilder pnr = new StringBuilder(PNR_LENGTH);
        for (int i = 0; i < PNR_LENGTH; i++) {
            pnr.append(PNR_LETTERS.charAt(random.nextInt(PNR_LETTERS.length())));
        }
        return pnr.toString();
    }
}
