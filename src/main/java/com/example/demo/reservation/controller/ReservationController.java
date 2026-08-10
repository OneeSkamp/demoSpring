package com.example.demo.reservation.controller;

import com.example.demo.reservation.dto.CreateReservationRequest;
import com.example.demo.reservation.dto.Reservation;
import com.example.demo.reservation.dto.ReservationSearchFilter;
import com.example.demo.reservation.dto.UpdateReservationRequest;
import com.example.demo.reservation.service.ReservationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservation")
public class ReservationController {
    private static final Logger log = LoggerFactory.getLogger(ReservationController.class);
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/{id}")
    public Reservation getReservationById(@PathVariable("id") Long id) {
        log.info("Called getReservationById: id=" + id);
        return reservationService.getReservationById(id);
    }

    @GetMapping()
    public Page<Reservation> getAllReservations(
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "0") Integer pageNumber
    ) {
        log.info("Called getAllReservations");
        var filter = new ReservationSearchFilter(roomId, userId, pageSize, pageNumber);
        return reservationService.searchAllByFilter(filter);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation createReservation(@RequestBody @Valid CreateReservationRequest reservationToCreate) {
        log.info("Called createReservation");
        return reservationService.createReservation(reservationToCreate);
    }

    @PutMapping("/{id}")
    public Reservation updateReservation(
            @PathVariable ("id") Long id,
            @RequestBody @Valid UpdateReservationRequest reservationToUpdate
    ) {
        log.info("Called update reservation id={}, reservationToUpdate={}", id, reservationToUpdate);
        return reservationService.updateReservation(id, reservationToUpdate);
    }

    @DeleteMapping ("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReservation(@PathVariable ("id") Long id) {
        log.info("Called delete reservation id={}", id);
        reservationService.deleteReservation(id);
    }

    @PostMapping("/{id}/approve")
    public Reservation approveReservation(@PathVariable ("id") Long id) {
        log.info("Called approveReservation id={}", id);
        return reservationService.approveReservation(id);
    }
}
