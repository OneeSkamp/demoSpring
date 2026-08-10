package com.example.demo.reservation.dto;

import com.example.demo.reservation.enums.ReservationStatus;
import com.example.demo.room.dto.Room;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

import java.time.LocalDate;

public record Reservation(
        @Null
        Long id,
        @NotNull
        Long userId,
        @NotNull
        Room room,
        @FutureOrPresent
        @NotNull
        LocalDate startDate,
        @FutureOrPresent
        @NotNull
        LocalDate endDate,
        ReservationStatus status
) {

}
