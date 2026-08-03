package com.example.demo.exception;

import com.example.demo.reservation.dto.Reservation;
import lombok.Getter;

public class ReservationConflictException extends RuntimeException {
    @Getter
    private final Reservation reservation;

    public ReservationConflictException(Reservation reservation) {
        super("Reservation " + reservation.id() + " has conflict");
        this.reservation = reservation;
    }
}
