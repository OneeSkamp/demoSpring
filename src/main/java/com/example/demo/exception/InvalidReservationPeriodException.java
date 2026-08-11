package com.example.demo.exception;

public class InvalidReservationPeriodException extends RuntimeException {
    public InvalidReservationPeriodException() {
        super("Start date must be 1 day earlier than end date");
    }
}
