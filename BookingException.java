package com.airline.service;

/** A booking rule failed. The message is safe to show to the user. */
public class BookingException extends Exception {
    private static final long serialVersionUID = 1L;

    public BookingException(String message) {
        super(message);
    }
}
