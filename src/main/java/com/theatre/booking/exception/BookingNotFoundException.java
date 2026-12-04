package com.theatre.booking.exception;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(Integer id) { super("Booking not found with ID: " + id); }
    public BookingNotFoundException(String message) { super(message); }
}
