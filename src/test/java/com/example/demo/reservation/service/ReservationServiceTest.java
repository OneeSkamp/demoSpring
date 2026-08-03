package com.example.demo.reservation.service;

import com.example.demo.exception.ReservationConflictException;
import com.example.demo.reservation.dto.Reservation;
import com.example.demo.reservation.entity.ReservationEntity;
import com.example.demo.reservation.enums.ReservationStatus;
import com.example.demo.reservation.mapper.ReservationMapper;
import com.example.demo.reservation.repository.ReservationRepository;
import jakarta.persistence.EntityExistsException;
import org.aspectj.apache.bcel.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository repository;

    @Mock
    private ReservationMapper reservationMapper;

    @InjectMocks
    private ReservationService service;

    @Test
    void shouldReturnReservationById() {

        Long reservationId = 1L;

        ReservationEntity entity = new ReservationEntity();

        entity.setId(reservationId);
        entity.setUserId(10L);
        entity.setRoomId(5L);
        entity.setStartDate(LocalDate.now());
        entity.setEndDate(LocalDate.now().plusDays(3));

        Reservation reservation = new Reservation(
                reservationId,
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                null
        );

        when(repository.findById(reservationId)).thenReturn(Optional.of(entity));

        when(reservationMapper.toDomain(entity)).thenReturn(reservation);

        Reservation result = service.getReservationById(reservationId);

        assertEquals(reservation, result);

        verify(repository).findById(reservationId);

        verify(reservationMapper).toDomain(entity);
    }

    @Test
    void shouldThrowExceptionWhenReservationNotFound() {
        Long reservationId = 999L;

        when(repository.findById(reservationId)).thenReturn(Optional.empty());
        EntityExistsException exception = assertThrows(EntityExistsException.class, () -> {
                            service.getReservationById(reservationId);
                        }
                );
        assertEquals("Not found reservation by id = " + reservationId, exception.getMessage());
        verify(repository).findById(reservationId);
        verifyNoInteractions(reservationMapper);
    }

    @Test
    void shouldThrowExceptionWhenReservationHasStatus() {
        Reservation reservation = new Reservation(
                null,
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                ReservationStatus.APPROVED
        );

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                    service.createReservation(reservation);
                }
        );

        assertEquals("status should be empty", exception.getMessage());
        verifyNoInteractions(repository);
        verifyNoInteractions(reservationMapper);
    }



    @Test
    void shouldThrowExceptionWhenEndDateBeforeStartDate() {
        Reservation reservation = new Reservation(
                null,
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().minusDays(1),
                null
        );

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
                    service.createReservation(reservation);
                }
        );

        assertEquals("start date must be 1 day earlier than end date", exception.getMessage());
        verifyNoInteractions(repository);
        verifyNoInteractions(reservationMapper);
    }

    @Test
    void shouldThrowExceptionWhenRoomAlreadyReserved() {
        Reservation reservation = new Reservation(
                null,
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3),
                null
        );

        when(repository.findConflictReservations(
                anyLong(),
                any(),
                any(),
                eq(ReservationStatus.APPROVED)
        )).thenReturn(List.of(1L));

        ReservationConflictException exception = assertThrows(ReservationConflictException.class, () -> {
                    service.createReservation(reservation);
                }
        );

        assertEquals("Reservation null has conflict", exception.getMessage());
        verify(repository).findConflictReservations(
                anyLong(),
                any(),
                any(),
                eq(ReservationStatus.APPROVED)
        );
        verifyNoInteractions(reservationMapper);
    }

    @Test
    void shouldCreateReservationSuccessfully() {

        ReservationEntity entity = new ReservationEntity();

        Reservation reservation = new Reservation(
                null,
                10L,
                5L,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 5),
                null
        );

        Reservation reservationToEquals = new Reservation(
                null,
                10L,
                5L,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 5),
                ReservationStatus.PENDING
        );


        when(repository.findConflictReservations(
                anyLong(),
                any(),
                any(),
                any()
        )).thenReturn(Collections.emptyList());


        when(reservationMapper.toEntity(reservation)).thenReturn(entity);

        when(repository.save(any(ReservationEntity.class))).thenReturn(entity);

        when(reservationMapper.toDomain(entity)).thenReturn(reservationToEquals);

        ArgumentCaptor<ReservationEntity> captor = ArgumentCaptor.forClass(ReservationEntity.class);

        Reservation result = service.createReservation(reservation);

        verify(repository).save(captor.capture());

        ReservationEntity savedEntity = captor.getValue();

        assertEquals(ReservationStatus.PENDING, savedEntity.getStatus());

        assertEquals(reservationToEquals, result);
    }
}