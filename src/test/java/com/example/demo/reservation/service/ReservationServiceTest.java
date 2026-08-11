package com.example.demo.reservation.service;

import com.example.demo.exception.InvalidReservationPeriodException;
import com.example.demo.exception.ReservationNotFoundException;
import com.example.demo.exception.RoomAlreadyReservedException;
import com.example.demo.reservation.dto.CreateReservationRequest;
import com.example.demo.reservation.dto.Reservation;
import com.example.demo.reservation.entity.ReservationEntity;
import com.example.demo.reservation.enums.ReservationStatus;
import com.example.demo.reservation.mapper.ReservationMapper;
import com.example.demo.reservation.repository.ReservationRepository;
import com.example.demo.room.dto.Room;
import com.example.demo.room.entity.RoomEntity;
import com.example.demo.room.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    @Mock
    private ReservationRepository repository;

    @Mock
    private RoomRepository roomRepository;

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
        entity.setRoom(createRoomEntity(5L, "Deluxe"));
        entity.setStartDate(LocalDate.now());
        entity.setEndDate(LocalDate.now().plusDays(3));

        Reservation reservation = new Reservation(
                reservationId,
                10L,
                createRoom(5L, "Deluxe"),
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

        verifyNoMoreInteractions(repository, reservationMapper);
    }

    @Test
    void shouldThrowExceptionWhenReservationNotFound() {
        Long reservationId = 999L;

        when(repository.findById(reservationId)).thenReturn(Optional.empty());
        ReservationNotFoundException exception = assertThrows(ReservationNotFoundException.class, () -> {
                            service.getReservationById(reservationId);
                        }
                );
        assertEquals("Reservation with id " + reservationId + " not found", exception.getMessage());
        verify(repository).findById(reservationId);
        verifyNoInteractions(reservationMapper);
    }

    @Test
    void shouldThrowExceptionWhenEndDateBeforeStartDate() {
        CreateReservationRequest reservation = new CreateReservationRequest(
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().minusDays(1)
        );

        InvalidReservationPeriodException exception = assertThrows(InvalidReservationPeriodException.class, () -> {
                    service.createReservation(reservation);
                }
        );

        assertEquals("Start date must be 1 day earlier than end date", exception.getMessage());
        verifyNoInteractions(repository);
        verifyNoInteractions(reservationMapper);
        verifyNoInteractions(roomRepository);
    }

    @Test
    void shouldThrowExceptionWhenRoomAlreadyReserved() {
        CreateReservationRequest reservation = new CreateReservationRequest(
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3)
        );

        when(roomRepository.findById(5L)).thenReturn(Optional.of(createRoomEntity(5L, "Deluxe")));

        when(repository.findConflictReservations(
                anyLong(),
                any(),
                any(),
                eq(ReservationStatus.APPROVED)
        )).thenReturn(List.of(1L));

        RoomAlreadyReservedException exception = assertThrows(RoomAlreadyReservedException.class, () -> {
                    service.createReservation(reservation);
                }
        );

        assertEquals("Room " + reservation.roomId() + " is already reserved", exception.getMessage());
        verify(roomRepository).findById(5L);

        verify(repository).findConflictReservations(
                anyLong(),
                any(),
                any(),
                eq(ReservationStatus.APPROVED)
        );

        verify(repository, never()).save(any());

        verifyNoInteractions(reservationMapper);
    }

    @Test
    void shouldCreateReservationSuccessfully() {
        CreateReservationRequest request = new CreateReservationRequest(
                10L,
                5L,
                LocalDate.now(),
                LocalDate.now().plusDays(3)
        );

        RoomEntity roomEntity = createRoomEntity(5L, "Deluxe");

        ReservationEntity savedEntity = new ReservationEntity();
        savedEntity.setId(1L);
        savedEntity.setUserId(10L);
        savedEntity.setRoom(roomEntity);
        savedEntity.setStartDate(request.startDate());
        savedEntity.setEndDate(request.endDate());
        savedEntity.setStatus(ReservationStatus.PENDING);

        Reservation expected = new Reservation(
                1L,
                10L,
                createRoom(5L, "Deluxe"),
                request.startDate(),
                request.endDate(),
                ReservationStatus.PENDING
        );

        when(roomRepository.findById(5L)).thenReturn(Optional.of(roomEntity));

        when(repository.findConflictReservations(
                anyLong(),
                any(),
                any(),
                eq(ReservationStatus.APPROVED)
        )).thenReturn(Collections.emptyList());

        when(repository.save(any(ReservationEntity.class))).thenReturn(savedEntity);

        when(reservationMapper.toDomain(savedEntity)).thenReturn(expected);

        ArgumentCaptor<ReservationEntity> captor = ArgumentCaptor.forClass(ReservationEntity.class);

        Reservation result = service.createReservation(request);

        verify(roomRepository).findById(5L);

        verify(repository).findConflictReservations(
                anyLong(),
                any(),
                any(),
                eq(ReservationStatus.APPROVED)
        );

        verify(repository).save(captor.capture());

        ReservationEntity actualEntity = captor.getValue();

        assertEquals(10L, actualEntity.getUserId());
        assertEquals(ReservationStatus.PENDING, actualEntity.getStatus());
        assertEquals(request.startDate(), actualEntity.getStartDate());
        assertEquals(request.endDate(), actualEntity.getEndDate());

        assertSame(roomEntity, actualEntity.getRoom());

        assertEquals(expected, result);

        verify(reservationMapper).toDomain(savedEntity);

        verifyNoMoreInteractions(roomRepository, repository, reservationMapper);
    }

    private Room createRoom(Long id, String name) {
        return new Room(id, name);
    }

    private RoomEntity createRoomEntity(Long id, String name) {
        return new RoomEntity(id, name);
    }
}