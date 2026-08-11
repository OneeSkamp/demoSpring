package com.example.demo.reservation.repository;
import com.example.demo.reservation.entity.ReservationEntity;
import com.example.demo.reservation.enums.ReservationStatus;
import com.example.demo.room.entity.RoomEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@DataJpaTest
class ReservationRepositoryTest {
    @Autowired
    ReservationRepository repository;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void shouldSave() {
        RoomEntity deluxe = saveRoom("Deluxe");

        ReservationEntity entity =
                saveReservation(3L, deluxe, 0, 4, ReservationStatus.PENDING);

        entityManager.flush();
        entityManager.clear();

        Optional<ReservationEntity> entityAfterSave = repository.findById(entity.getId());
        assertThat(entityAfterSave).isPresent();
        ReservationEntity savedEntity = entityAfterSave.get();

        assertThat(savedEntity.getId()).isNotNull();
        assertThat(savedEntity.getUserId()).isEqualTo(3L);
        assertThat(savedEntity.getRoom().getName()).isEqualTo("Deluxe");
        assertThat(savedEntity.getStatus()).isEqualTo(ReservationStatus.PENDING);
    }

    @Test
    void shouldFindConflictReservations() {

        RoomEntity deluxe = saveRoom("Deluxe");
        RoomEntity standard = saveRoom("Standard");

        ReservationEntity entity1 =
                saveReservation(3L, deluxe, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, deluxe, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, standard, 0, 7, ReservationStatus.PENDING);

        var conflicts = repository.findConflictReservations(
                entity1.getRoom().getId(),
                entity1.getStartDate(),
                entity1.getEndDate(),
                entity1.getStatus()
        );

        assertThat(conflicts).containsExactlyInAnyOrder(entity1.getId(), entity2.getId());
    }

    @Test
    void shouldSearchReservationsByRoomId() {
        RoomEntity deluxe = saveRoom( "Deluxe");
        RoomEntity standard = saveRoom("Standard");

        ReservationEntity entity1 =
                saveReservation(3L, deluxe, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, deluxe, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, standard, 0, 7, ReservationStatus.PENDING);

        entityManager.flush();
        entityManager.clear();

        Page<ReservationEntity> result = repository.searchByFilter(
                deluxe.getId(),
                null,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).extracting(ReservationEntity::getId)
                .containsExactlyInAnyOrder(
                        entity1.getId(),
                        entity2.getId()
                );

        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    void shouldSearchReservationsByUserId() {
        RoomEntity deluxe = saveRoom("Deluxe");
        RoomEntity standard = saveRoom("Standard");

        ReservationEntity entity1 =
                saveReservation(3L, deluxe, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, deluxe, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, standard, 0, 7, ReservationStatus.PENDING);

        entityManager.flush();
        entityManager.clear();

        Page<ReservationEntity> result = repository.searchByFilter(
                null,
                3L,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).extracting(ReservationEntity::getId)
                .containsExactlyInAnyOrder(entity1.getId(), entity3.getId());

        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    void shouldSearchReservationsByRoomIdAndUserId() {
        RoomEntity deluxe = saveRoom("Deluxe");
        RoomEntity standard = saveRoom("Standard");

        ReservationEntity entity1 =
                saveReservation(3L, deluxe, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, deluxe, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, standard, 0, 7, ReservationStatus.PENDING);

        entityManager.flush();
        entityManager.clear();

        Page<ReservationEntity> result = repository.searchByFilter(
                deluxe.getId(),
                3L,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).extracting(ReservationEntity::getId)
                .containsExactlyInAnyOrder(entity1.getId());

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void shouldReturnAllReservationsWhenFiltersAreNull() {
        RoomEntity deluxe = saveRoom("Deluxe");
        RoomEntity standard = saveRoom("Standard");

        ReservationEntity entity1 =
                saveReservation(3L, deluxe, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, deluxe, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, standard, 0, 7, ReservationStatus.PENDING);

        entityManager.flush();
        entityManager.clear();

        Page<ReservationEntity> result = repository.searchByFilter(
                null,
                null,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).extracting(ReservationEntity::getId)
                .containsExactlyInAnyOrder(entity1.getId(), entity2.getId(), entity3.getId());

        assertThat(result.getTotalElements()).isEqualTo(3);
    }

    @Test
    void shouldFindConflictReservationsExceptCurrentReservation () {
        RoomEntity deluxe = saveRoom("Deluxe");
        RoomEntity standard = saveRoom("Standard");

        ReservationEntity entity1 =
                saveReservation(3L, deluxe, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, deluxe, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, standard, 0, 7, ReservationStatus.PENDING);

        entityManager.flush();
        entityManager.clear();

        var conflicts = repository.findConflictReservationsExceptReservation(
                entity1.getRoom().getId(),
                entity1.getStartDate(),
                entity1.getEndDate(),
                entity1.getStatus(),
                entity1.getId()
        );

        assertThat(conflicts).containsExactly(entity2.getId());
    }

    private ReservationEntity saveReservation(
            Long userId,
            RoomEntity room,
            int startDayOffset,
            int endDayOffset,
            ReservationStatus status
    ) {
        LocalDate today = LocalDate.now();

        var entity = new ReservationEntity();
        entity.setUserId(userId);
        entity.setRoom(room);
        entity.setStartDate(today.plusDays(startDayOffset));
        entity.setEndDate(today.plusDays(endDayOffset));
        entity.setStatus(status);

        return repository.save(entity);
    }

    private RoomEntity saveRoom(String name) {
        RoomEntity room = new RoomEntity();
        room.setName(name);

        return entityManager.persistAndFlush(room);
    }
}


