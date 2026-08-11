package com.example.demo.exception;
import java.time.LocalDate;

public class RoomAlreadyReservedException extends RuntimeException {
    public RoomAlreadyReservedException(Long roomId, LocalDate startDate, LocalDate endDate) {
        super("Room " + roomId + " is already reserved");
    }
}
