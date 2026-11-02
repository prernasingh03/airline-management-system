package com.airline.ui;

import com.airline.dao.FlightDao;
import com.airline.dao.PassengerDao;
import com.airline.dao.ReservationDao;
import com.airline.model.Passenger;
import com.airline.model.User;
import com.airline.service.BookingException;
import com.airline.service.BookingService;
import java.sql.SQLException;

/** Options for regular users. Every query is limited to the logged-in user's own records. */
public class UserMenu {
    private final Input input;
    private final User user;
    private final FlightDao flightDao = new FlightDao();
    private final PassengerDao passengerDao = new PassengerDao();
    private final ReservationDao reservationDao = new ReservationDao();
    private final BookingService bookingService = new BookingService();

    public UserMenu(Input input, User user) {
        this.input = input;
        this.user = user;
    }

    public void show() {
        while (true) {
            System.out.println("""

                    --- User Menu ---
                    1. Search flights
                    2. Add a passenger
                    3. My passengers
                    4. Book a ticket
                    5. My reservations
                    6. Cancel a reservation
                    0. Log out""");
            String choice = input.text("Choose");
            try {
                switch (choice) {
                    case "1" -> searchFlights();
                    case "2" -> addPassenger();
                    case "3" -> Printer.passengers(passengerDao.findByUser(user.id()));
                    case "4" -> book();
                    case "5" -> Printer.reservations(reservationDao.findByUser(user.id()));
                    case "6" -> cancel();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                Printer.databaseError(e);
            }
        }
    }

    private void searchFlights() throws SQLException {
        String origin = input.optionalText("From (blank for any)");
        String destination = input.optionalText("To (blank for any)");
        Printer.flights(flightDao.searchUpcoming(origin, destination));
    }

    private void addPassenger() throws SQLException {
        passengerDao.create(new Passenger(0, user.id(), input.text("Full name"), input.text("Email"),
                input.text("Phone"), input.text("Passport number")));
        System.out.println("Passenger added.");
    }

    private void book() throws SQLException {
        Printer.flights(flightDao.searchUpcoming("", ""));
        int flightId = input.number("Flight ID");
        Printer.passengers(passengerDao.findByUser(user.id()));
        int passengerId = input.number("Passenger ID");
        try {
            System.out.println("Booked. Your PNR is " + bookingService.book(user, flightId, passengerId));
        } catch (BookingException e) {
            System.out.println(e.getMessage());
        }
    }

    private void cancel() throws SQLException {
        Printer.reservations(reservationDao.findByUser(user.id()));
        boolean cancelled = bookingService.cancel(user, input.number("Reservation ID"));
        System.out.println(cancelled ? "Reservation cancelled." : "No active reservation with that ID.");
    }
}
