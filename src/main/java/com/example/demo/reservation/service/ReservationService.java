package com.example.demo.reservation.service;

import com.example.demo.exception.ReservationConflictException;
import com.example.demo.reservation.dto.CreateReservationRequest;
import com.example.demo.reservation.dto.Reservation;
import com.example.demo.reservation.dto.ReservationSearchFilter;
import com.example.demo.reservation.dto.UpdateReservationRequest;
import com.example.demo.reservation.enums.ReservationStatus;
import com.example.demo.reservation.entity.ReservationEntity;
import com.example.demo.reservation.mapper.ReservationMapper;
import com.example.demo.reservation.repository.ReservationRepository;
import com.example.demo.room.repository.RoomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class ReservationService {

    private final ReservationRepository repository;
    private final RoomRepository roomRepository;
    private final ReservationMapper reservationMapper;

    public ReservationService(
            ReservationRepository repository,
            RoomRepository roomRepository,
            ReservationMapper reservationMapper
    ) {
            this.repository = repository;
            this.roomRepository = roomRepository;
            this.reservationMapper = reservationMapper;
    }

    public Reservation getReservationById(Long id) {
        ReservationEntity reservationEntity = repository.findById(id).orElseThrow(() -> new NoSuchElementException(
                "Not found reservation by id = " + id));

        return reservationMapper.toDomain(reservationEntity);
    }

    public Page<Reservation> searchAllByFilter(
            ReservationSearchFilter filter
    ) {

        Pageable pageable = PageRequest.of(filter.pageNumber(), filter.pageSize());
        Page<ReservationEntity> entities = repository.searchByFilter(filter.roomId(), filter.userId(), pageable);

        return entities.map(reservationMapper::toDomain);
    }

    public Reservation createReservation(CreateReservationRequest reservationToCreate) {
        validateDates(reservationToCreate.startDate(), reservationToCreate.endDate());

        var room = roomRepository.findById(reservationToCreate.roomId())
                .orElseThrow(() -> new NoSuchElementException("Room not found"));

        if (isReservationConflict(
                reservationToCreate.roomId(),
                reservationToCreate.startDate(),
                reservationToCreate.endDate()
        )) {
            throw new ReservationConflictException(
                    reservationToCreate.roomId(),
                    reservationToCreate.startDate(),
                    reservationToCreate.endDate());
        }

        var entityToSave = new ReservationEntity();
        entityToSave.setRoom(room);
        entityToSave.setUserId(reservationToCreate.userId());
        entityToSave.setStartDate(reservationToCreate.startDate());
        entityToSave.setEndDate(reservationToCreate.endDate());
        entityToSave.setStatus(ReservationStatus.PENDING);

        return reservationMapper.toDomain(repository.save(entityToSave));
    }

    public Reservation updateReservation(Long id, UpdateReservationRequest reservationToUpdate) {
        validateDates(reservationToUpdate.startDate(), reservationToUpdate.endDate());

        var reservationEntity = repository.findById(id).orElseThrow(() -> new NoSuchElementException(
                "Not found reservation by id" + id));

        if  (reservationEntity.getStatus() != ReservationStatus.PENDING ) {
            throw new IllegalStateException("Cannot modify");
        }

        if (isReservationConflictExceptReservation(
                reservationEntity.getRoom().getId(),
                reservationToUpdate.startDate(),
                reservationToUpdate.endDate(),
                reservationEntity.getId()
        )) {
            throw new ReservationConflictException(
                    reservationEntity.getRoom().getId(),
                    reservationToUpdate.startDate(),
                    reservationToUpdate.endDate()
            );
        }

        reservationEntity.setStartDate(reservationToUpdate.startDate());
        reservationEntity.setEndDate(reservationToUpdate.endDate());

        return reservationMapper.toDomain(repository.save(reservationEntity));
    }

    public void deleteReservation(Long id) {
        var reservation = repository.findById(id).orElseThrow(() ->
                new NoSuchElementException("Not found reservation by id " + id));

        repository.delete(reservation);
    }

    public Reservation approveReservation(Long id) {
        var reservationEntity = repository.findById(id).orElseThrow(() -> new NoSuchElementException(
                "Not found reservation by id" + id));

        if  (reservationEntity.getStatus() != ReservationStatus.PENDING ) {
            throw new IllegalStateException("Reservation is already approved");
        }

        if (isReservationConflict(
                reservationEntity.getRoom().getId(),
                reservationEntity.getStartDate(),
                reservationEntity.getEndDate()
        )) {
            throw new IllegalStateException("Room is already reserved for selected dates");
        }

        reservationEntity.setStatus(ReservationStatus.APPROVED);
        repository.save(reservationEntity);
        return reservationMapper.toDomain(reservationEntity);
    }

    private boolean isReservationConflict(Long roomId, LocalDate startDate, LocalDate endDate) {
        List<Long> conflictingIds = repository.findConflictReservations(
                roomId,
                startDate,
                endDate,
                ReservationStatus.APPROVED
        );
        return !conflictingIds.isEmpty();
    }

    private boolean isReservationConflictExceptReservation(
            Long roomId,
            LocalDate startDate,
            LocalDate endDate,
            Long reservationId
    ) {
            List<Long> conflictingIds = repository.findConflictReservationsExceptReservation(
                    roomId,
                    startDate,
                    endDate,
                    ReservationStatus.APPROVED,
                    reservationId
            );

        return !conflictingIds.isEmpty();
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("start date must be 1 day earlier than end date");
        }
    }
}
