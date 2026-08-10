package com.example.demo.reservation.repository;

import com.example.demo.reservation.entity.ReservationEntity;
import com.example.demo.reservation.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {

    @Query("""
    SELECT r FROM ReservationEntity r
    WHERE (:roomId IS NULL OR r.room.id = :roomId)
      AND (:userId IS NULL OR r.userId = :userId)
""")
    Page<ReservationEntity> searchByFilter(
            @Param("roomId") Long roomId,
            @Param("userId") Long userId,
            Pageable pageable
    );

    @Query("""
        SELECT r.id from ReservationEntity r
        WHERE r.room.id = :roomId
        AND :startDate < r.endDate
        AND r.startDate < :endDate
        AND r.status = :status
""")
    List<Long> findConflictReservations(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") ReservationStatus status
    );

    @Query("""
        SELECT r.id from ReservationEntity r
        WHERE r.room.id = :roomId
        AND :startDate < r.endDate
        AND r.startDate < :endDate
        AND r.status = :status
        AND r.id <> :excludeReservationId
""")
    List<Long> findConflictReservationsExceptReservation(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") ReservationStatus status,
            @Param("excludeReservationId") Long excludeReservationId
    );
}
