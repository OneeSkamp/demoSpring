package com.example.demo.reservation.service;

import com.example.demo.exception.ReservationConflictException;
import com.example.demo.reservation.dto.Reservation;
import com.example.demo.reservation.dto.ReservationSearchFilter;
import com.example.demo.reservation.enums.ReservationStatus;
import com.example.demo.reservation.entity.ReservationEntity;
import com.example.demo.reservation.mapper.ReservationMapper;
import com.example.demo.reservation.repository.ReservationRepository;
import jakarta.persistence.EntityExistsException;
import org.springframework.boot.json.JsonParseException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class ReservationService {

    private final ReservationRepository repository;
    private final ReservationMapper reservationMapper;

    public ReservationService(ReservationRepository repository, ReservationMapper reservationMapper) {
        this.repository = repository;
        this.reservationMapper = reservationMapper;
    }

    public Reservation getReservationById(Long id) {
        ReservationEntity reservationEntity = repository.findById(id).orElseThrow(() -> new EntityExistsException(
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

    public Reservation createReservation(Reservation reservationToCreate) {
        if (reservationToCreate.status() != null) {
            throw new IllegalArgumentException("status should be empty");
        }

        if (!reservationToCreate.endDate().isAfter(reservationToCreate.startDate())) {
            throw new IllegalArgumentException("start date must be 1 day earlier than end date");
        }

        var isConflict = isReservationConflict(
                reservationToCreate.roomId(),
                reservationToCreate.startDate(),
                reservationToCreate.endDate()
        );

        if (isConflict) {
            throw new ReservationConflictException(reservationToCreate);
        }

        var entityToSave = reservationMapper.toEntity(reservationToCreate);
        entityToSave.setStatus(ReservationStatus.PENDING);

        return reservationMapper.toDomain(repository.save(entityToSave));
    }

    public Reservation updateReservation(Long id, Reservation reservationToUpdate) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Not found reservation by id" + id);
        }

        var reservationEntity = repository.findById(id).orElseThrow(() -> new NoSuchElementException(
                "Not found reservation by id" + id));

        if  (reservationEntity.getStatus() != ReservationStatus.PENDING ) {
            throw new IllegalStateException("Cannot modify");
        }

        var updatedReservation = reservationMapper.toEntity(reservationToUpdate);
        updatedReservation.setId(reservationEntity.getId());
        updatedReservation.setStatus(ReservationStatus.PENDING);

        return reservationMapper.toDomain(repository.save(updatedReservation));
    }

    public void deleteReservation(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Not found reservation by id" + id);
        }
        repository.deleteById(id);
    }

    public Reservation approveReservation(Long id) {
        var reservationEntity = repository.findById(id).orElseThrow(() -> new NoSuchElementException(
                "Not found reservation by id" + id));

        if  (reservationEntity.getStatus() != ReservationStatus.PENDING ) {
            throw new IllegalStateException("Reservation is already approved");
        }

        var isConflict = isReservationConflict(
                reservationEntity.getRoomId(),
                reservationEntity.getStartDate(),
                reservationEntity.getEndDate()
        );

        if (isConflict) {
            throw new IllegalStateException("Room is already reserved for selected dates");
        }

        reservationEntity.setStatus(ReservationStatus.APPROVED);
        repository.save(reservationEntity);
        return reservationMapper.toDomain(reservationEntity);
    }

    public boolean isReservationConflict(Long roomId, LocalDate startDate, LocalDate endDate) {
        List<Long> conflictingIds = repository.findConflictReservations(
                roomId,
                startDate,
                endDate,
                ReservationStatus.APPROVED
        );
        return !conflictingIds.isEmpty();
    }
}
