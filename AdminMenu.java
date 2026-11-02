package com.airline.ui;

import com.airline.dao.FlightDao;
import com.airline.dao.PassengerDao;
import com.airline.dao.ReservationDao;
import com.airline.dao.StaffDao;
import com.airline.model.Flight;
import com.airline.model.Passenger;
import com.airline.model.Staff;
import com.airline.model.User;
import com.airline.service.AuthService;
import com.airline.service.BookingException;
import com.airline.service.BookingService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

/** Options for administrators. Main opens this menu only after checking the user's role. */
public class AdminMenu {
    private final Input input;
    private final User admin;
    private final FlightDao flightDao = new FlightDao();
    private final PassengerDao passengerDao = new PassengerDao();
    private final ReservationDao reservationDao = new ReservationDao();
    private final StaffDao staffDao = new StaffDao();
    private final BookingService bookingService = new BookingService();
    private final AuthService authService = new AuthService();

    public AdminMenu(Input input, User admin) {
        this.input = input;
        this.admin = admin;
    }

    public void show() {
        while (true) {
            System.out.println("""

                    --- Admin Menu ---
                    1. Manage flights
                    2. Manage passengers
                    3. Manage reservations
                    4. Manage staff
                    5. Add an administrator
                    0. Log out""");
            String choice = input.text("Choose");
            try {
                switch (choice) {
                    case "1" -> manageFlights();
                    case "2" -> managePassengers();
                    case "3" -> manageReservations();
                    case "4" -> manageStaff();
                    case "5" -> addAdmin();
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

    private void manageFlights() throws SQLException {
        Printer.flights(flightDao.findAll());
        System.out.println("1. Add  2. Update  3. Delete  0. Back");
        switch (input.text("Choose")) {
            case "1" -> {
                flightDao.create(readFlight(0));
                System.out.println("Flight added.");
            }
            case "2" -> updateFlight();
            case "3" -> report(flightDao.delete(input.number("Flight ID")), "Flight deleted.");
            default -> { }
        }
    }

    private void updateFlight() throws SQLException {
        int id = input.number("Flight ID");
        if (flightDao.findById(id).isEmpty()) {
            System.out.println("Flight not found.");
            return;
        }
        boolean updated = flightDao.update(readFlight(id));
        System.out.println(updated ? "Flight updated." : "Total seats cannot be below the seats already booked.");
    }

    private Flight readFlight(int id) {
        String flightNumber = input.text("Flight number").toUpperCase();
        String origin = input.text("From");
        String destination = input.text("To");
        LocalDateTime departure = input.dateTime("Departure");
        LocalDateTime arrival = input.dateTime("Arrival");
        while (!arrival.isAfter(departure)) {
            System.out.println("Arrival must be after departure.");
            arrival = input.dateTime("Arrival");
        }
        int seats = input.positiveNumber("Total seats");
        BigDecimal price = input.money("Price");
        return new Flight(id, flightNumber, origin, destination, departure, arrival, seats, seats, price);
    }

    private void managePassengers() throws SQLException {
        Printer.passengers(passengerDao.findAll());
        System.out.println("1. Update  2. Delete  0. Back");
        switch (input.text("Choose")) {
            case "1" -> updatePassenger();
            case "2" -> report(passengerDao.delete(input.number("Passenger ID")), "Passenger deleted.");
            default -> { }
        }
    }

    private void updatePassenger() throws SQLException {
        int id = input.number("Passenger ID");
        Optional<Passenger> existing = passengerDao.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Passenger not found.");
            return;
        }
        passengerDao.update(new Passenger(id, existing.get().userId(), input.text("Full name"),
                input.text("Email"), input.text("Phone"), input.text("Passport number")));
        System.out.println("Passenger updated.");
    }

    private void manageReservations() throws SQLException {
        Printer.reservations(reservationDao.findAll());
        System.out.println("1. Book for a passenger  2. Change seat  3. Cancel  0. Back");
        switch (input.text("Choose")) {
            case "1" -> book();
            case "2" -> report(reservationDao.changeSeat(input.number("Reservation ID"),
                    input.positiveNumber("New seat")), "Seat changed.");
            case "3" -> report(bookingService.cancel(admin, input.number("Reservation ID")),
                    "Reservation cancelled.");
            default -> { }
        }
    }

    private void book() throws SQLException {
        Printer.flights(flightDao.searchUpcoming("", ""));
        int flightId = input.number("Flight ID");
        Printer.passengers(passengerDao.findAll());
        int passengerId = input.number("Passenger ID");
        try {
            System.out.println("Booked. PNR: " + bookingService.book(admin, flightId, passengerId));
        } catch (BookingException e) {
            System.out.println(e.getMessage());
        }
    }

    private void manageStaff() throws SQLException {
        Printer.staff(staffDao.findAll());
        System.out.println("1. Add  2. Update  3. Delete  0. Back");
        switch (input.text("Choose")) {
            case "1" -> {
                staffDao.create(readStaff(0));
                System.out.println("Staff member added.");
            }
            case "2" -> report(staffDao.update(readStaff(input.number("Staff ID"))), "Staff member updated.");
            case "3" -> report(staffDao.delete(input.number("Staff ID")), "Staff member deleted.");
            default -> { }
        }
    }

    private Staff readStaff(int id) {
        return new Staff(id, input.text("Full name"), input.text("Designation"),
                input.text("Email"), input.text("Phone"));
    }

    private void addAdmin() throws SQLException {
        authService.register(input.text("New admin username"), input.text("Password"), "ADMIN");
        System.out.println("Administrator added.");
    }

    private void report(boolean success, String message) {
        System.out.println(success ? message : "Record not found, or the change is not allowed.");
    }
}
