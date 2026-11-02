package com.airline.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Flight(int id, String flightNumber, String origin, String destination,
                     LocalDateTime departureTime, LocalDateTime arrivalTime,
                     int totalSeats, int availableSeats, BigDecimal price) {
}
