package com.airline.ui;

import com.airline.model.Flight;
import com.airline.model.Passenger;
import com.airline.model.Reservation;
import com.airline.model.Staff;
import java.sql.SQLException;
import java.util.List;

/** Prints records as console tables and turns database errors into readable messages. */
public final class Printer {
    private Printer() {
    }

    public static void flights(List<Flight> flights) {
        if (flights.isEmpty()) {
            System.out.println("No flights found.");
            return;
        }
        String format = "%-4s %-8s %-15s %-15s %-17s %-17s %-11s %10s%n";
        System.out.printf(format, "ID", "Flight", "From", "To", "Departs", "Arrives", "Seats left", "Price");
        for (Flight f : flights) {
            System.out.printf(format, f.id(), f.flightNumber(), f.origin(), f.destination(),
                    f.departureTime().format(Input.DATE_TIME), f.arrivalTime().format(Input.DATE_TIME),
                    f.availableSeats() + "/" + f.totalSeats(), f.price());
        }
    }

    public static void passengers(List<Passenger> passengers) {
        if (passengers.isEmpty()) {
            System.out.println("No passengers found.");
            return;
        }
        String format = "%-4s %-25s %-28s %-15s %-12s%n";
        System.out.printf(format, "ID", "Name", "Email", "Phone", "Passport");
        for (Passenger p : passengers) {
            System.out.printf(format, p.id(), p.fullName(), p.email(), p.phone(), p.passportNumber());
        }
    }

    public static void reservations(List<Reservation> reservations) {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }
        String format = "%-4s %-7s %-8s %-27s %-17s %-25s %-5s %-10s%n";
        System.out.printf(format, "ID", "PNR", "Flight", "Route", "Departs", "Passenger", "Seat", "Status");
        for (Reservation r : reservations) {
            System.out.printf(format, r.id(), r.pnr(), r.flightNumber(), r.origin() + " -> " + r.destination(),
                    r.departureTime().format(Input.DATE_TIME), r.passengerName(),
                    r.seatNumber() == null ? "-" : r.seatNumber(), r.status());
        }
    }

    public static void staff(List<Staff> members) {
        if (members.isEmpty()) {
            System.out.println("No staff found.");
            return;
        }
        String format = "%-4s %-25s %-18s %-28s %-15s%n";
        System.out.printf(format, "ID", "Name", "Designation", "Email", "Phone");
        for (Staff s : members) {
            System.out.printf(format, s.id(), s.fullName(), s.designation(), s.email(), s.phone());
        }
    }

    /** SQLSTATE class 23 means a constraint such as UNIQUE or FOREIGN KEY was broken. */
    public static void databaseError(SQLException e) {
        String state = e.getSQLState();
        if (state != null && state.startsWith("23")) {
            System.out.println("Not saved: the value already exists, or this record is used elsewhere.");
        } else {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
