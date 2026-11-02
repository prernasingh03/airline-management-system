package com.airline.model;

public record Passenger(int id, int userId, String fullName, String email,
                        String phone, String passportNumber) {
}
