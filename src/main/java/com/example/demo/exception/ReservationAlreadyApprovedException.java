package com.example.demo.exception;

public class ReservationAlreadyApprovedException extends RuntimeException {
    public ReservationAlreadyApprovedException(Long id) {
        super("Reservation " + id + " is already approved");
    }
}
