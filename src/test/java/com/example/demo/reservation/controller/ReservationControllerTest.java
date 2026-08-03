package com.example.demo.reservation.controller;

import com.example.demo.exception.ReservationConflictException;
import com.example.demo.reservation.dto.Reservation;
import com.example.demo.reservation.enums.ReservationStatus;
import com.example.demo.reservation.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationController.class)
public class ReservationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    private ReservationService reservationService;

    @Test
    void shouldReturnReservationById() throws Exception {
        Reservation reservation = new Reservation(
                1L,
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                ReservationStatus.PENDING
        );

        when(reservationService.getReservationById(1L)).thenReturn(reservation);

        mockMvc.perform(MockMvcRequestBuilders.get("/reservation/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.roomId").value(5));

        verify(reservationService).getReservationById(1L);
    }

    @Test
    void shouldCreateReservation() throws Exception {
        Reservation reservation = new Reservation(
                null,
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                null
        );

        Reservation reservationAfterService = new Reservation(
                1L,
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                ReservationStatus.PENDING
        );

        when(reservationService.createReservation(any(Reservation.class)))
                .thenReturn(reservationAfterService);

        String json = objectMapper.writeValueAsString(reservation);

        mockMvc.perform(post("/reservation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.roomId").value(5));

        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationService).createReservation(captor.capture());

        Reservation actual = captor.getValue();
        assertEquals(10L, actual.userId());
        assertEquals(5L, actual.roomId());
        assertNull(actual.id());
    }

    @Test
    void shouldReturnBadRequestWhenRoomIdIsNull() throws Exception {
        Reservation reservation = new Reservation(
                null,
                10L,
                null,
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                null
        );

        String json = objectMapper.writeValueAsString(reservation);

        mockMvc.perform(post("/reservation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reservationService);
    }

    @Test
    void shouldReturnReservationConflictException() throws Exception {
        Reservation reservation = new Reservation(
                null,
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                null
        );

        when(reservationService.createReservation(any(Reservation.class)))
                .thenThrow(new ReservationConflictException(reservation));

        String json = objectMapper.writeValueAsString(reservation);

        mockMvc.perform(post("/reservation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isConflict());

        verify(reservationService).createReservation(any());
    }
}
