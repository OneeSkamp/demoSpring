package com.example.demo.reservation.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateReservationRequest(

        @NotNull
        Long userId,

        @NotNull
        Long roomId,

        @FutureOrPresent
        @NotNull
        LocalDate startDate,

        @FutureOrPresent
        @NotNull
        LocalDate endDate
) {
}