package com.airline.model;

import java.time.LocalDateTime;

/** A reservation joined with its flight and passenger details, ready to display. */
public record Reservation(int id, String pnr, String flightNumber, String origin, String destination,
                          LocalDateTime departureTime, String passengerName,
                          Integer seatNumber, String status) {
}
