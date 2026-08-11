package com.example.demo.exception;

public class ReservationModificationNotAllowedException extends RuntimeException {
    public ReservationModificationNotAllowedException(Long id) {
        super("Reservation with id " + id + "cannot be modified");
    }
}
