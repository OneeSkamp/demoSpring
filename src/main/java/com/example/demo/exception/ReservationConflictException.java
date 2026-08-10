package com.example.demo.exception;

import java.time.LocalDate;

public class ReservationConflictException extends RuntimeException {

    public ReservationConflictException(Long roomId, LocalDate startDate, LocalDate endDate) {
        super("Room " + roomId + " has conflict");
    }
}
