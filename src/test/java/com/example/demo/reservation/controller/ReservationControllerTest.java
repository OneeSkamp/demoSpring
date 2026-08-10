package com.example.demo.reservation.controller;

import com.example.demo.exception.ReservationConflictException;
import com.example.demo.reservation.dto.CreateReservationRequest;
import com.example.demo.reservation.dto.Reservation;
import com.example.demo.reservation.dto.UpdateReservationRequest;
import com.example.demo.reservation.enums.ReservationStatus;
import com.example.demo.reservation.service.ReservationService;
import com.example.demo.room.dto.Room;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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
                createRoom(5L, "Deluxe"),
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                ReservationStatus.PENDING
        );

        when(reservationService.getReservationById(1L)).thenReturn(reservation);

        mockMvc.perform(get("/reservation/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(10))
                .andExpect(jsonPath("$.room.id").value(5))
                .andExpect(jsonPath("$.room.name").value("Deluxe"));

        verify(reservationService).getReservationById(1L);
    }

    @Test
    void shouldCreateReservation() throws Exception {
        CreateReservationRequest request  = new CreateReservationRequest(
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3)
        );

        Reservation reservationAfterService = new Reservation(
                1L,
                10L,
                createRoom(5L, "Deluxe"),
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                ReservationStatus.PENDING
        );

        when(reservationService.createReservation(any(CreateReservationRequest.class)))
                .thenReturn(reservationAfterService);

        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/reservation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(10))
                .andExpect(jsonPath("$.room.id").value(5))
                .andExpect(jsonPath("$.room.name").value("Deluxe"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        ArgumentCaptor<CreateReservationRequest> captor = ArgumentCaptor.forClass(CreateReservationRequest.class);
        verify(reservationService).createReservation(captor.capture());

        CreateReservationRequest actual = captor.getValue();
        assertEquals(10L, actual.userId());
        assertEquals(5L, actual.roomId());
    }

    @Test
    void shouldReturnBadRequestWhenRoomIdIsNull() throws Exception {
        CreateReservationRequest request = new CreateReservationRequest(
                10L,
                null,
                LocalDate.now(),
                LocalDate.now().plusDays(3)
        );

        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/reservation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reservationService);
    }

    @Test
    void shouldReturnReservationConflictException() throws Exception {
        CreateReservationRequest request = new CreateReservationRequest(
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3)
        );

        when(reservationService.createReservation(any(CreateReservationRequest.class)))
                .thenThrow(new ReservationConflictException(
                        request.roomId(),
                        request.startDate(),
                        request.endDate())
                );

        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/reservation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isConflict());

        verify(reservationService).createReservation(any());
    }

    @Test
    void shouldUpdateReservation() throws Exception {

        UpdateReservationRequest request = new UpdateReservationRequest(
                LocalDate.now(),
                LocalDate.now().plusDays(3)
        );


        Reservation updatedReservation = new Reservation(
                1L,
                10L,
                createRoom(5L, "Deluxe"),
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                ReservationStatus.PENDING
        );


        when(reservationService.updateReservation(eq(1L), any(UpdateReservationRequest.class)))
                .thenReturn(updatedReservation);


        String json = objectMapper.writeValueAsString(request);


        mockMvc.perform(put("/reservation/1")
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(10))
                .andExpect(jsonPath("$.room.id").value(5))
                .andExpect(jsonPath("$.room.name").value("Deluxe"))
                .andExpect(jsonPath("$.status").value("PENDING"));


        ArgumentCaptor<UpdateReservationRequest> captor = ArgumentCaptor.forClass(UpdateReservationRequest.class);

        verify(reservationService).updateReservation(eq(1L), captor.capture());

        UpdateReservationRequest actual = captor.getValue();

        assertEquals(updatedReservation.startDate(), actual.startDate());
        assertEquals(updatedReservation.endDate(), actual.endDate());
    }

    @Test
    void shouldDeleteReservation() throws Exception {

        mockMvc.perform(delete("/reservation/1"))
                .andExpect(status().isNoContent());

        verify(reservationService).deleteReservation(1L);
        verifyNoMoreInteractions(reservationService);
    }

    @Test
    void shouldApproveReservation() throws Exception {
        Reservation approvedReservation = new Reservation(
                1L,
                10L,
                createRoom(5L, "Deluxe"),
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                ReservationStatus.APPROVED
        );

        when(reservationService.approveReservation(1L)).thenReturn(approvedReservation);

        mockMvc.perform(post("/reservation/1/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(10))
                .andExpect(jsonPath("$.room.id").value(5))
                .andExpect(jsonPath("$.room.name").value("Deluxe"))
                .andExpect(jsonPath("$.status").value("APPROVED"));

        verify(reservationService).approveReservation(1L);
    }

    private Room createRoom(Long id, String name) {
        return new Room(id, name);
    }
}
