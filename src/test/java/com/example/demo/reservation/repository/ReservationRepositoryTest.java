package com.example.demo.reservation.repository;
import com.example.demo.reservation.entity.ReservationEntity;
import com.example.demo.reservation.enums.ReservationStatus;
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
/*    @Autowired
    ReservationRepository repository;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void shouldSave() {
        ReservationEntity entity =
                saveReservation(3L, 5L, 0, 4, ReservationStatus.PENDING);

        entityManager.flush();
        entityManager.clear();
        Optional<ReservationEntity> entityAfterSave = repository.findById(entity.getId());
        assertThat(entityAfterSave).isPresent();
        ReservationEntity savedEntity = entityAfterSave.get();

        assertThat(savedEntity.getId()).isNotNull();
        assertThat(savedEntity.getUserId()).isEqualTo(3L);
        assertThat(savedEntity.getRoomId()).isEqualTo(5L);
        assertThat(savedEntity.getStatus()).isEqualTo(ReservationStatus.PENDING);
    }

    @Test
    void shouldFindConflictReservations() {
        ReservationEntity entity1 =
                saveReservation(3L, 5L, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, 5L, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, 6L, 0, 7, ReservationStatus.PENDING);

        var conflicts = repository.findConflictReservations(
                entity1.getRoomId(),
                entity1.getStartDate(),
                entity1.getEndDate(),
                entity1.getStatus()
        );

        assertThat(conflicts).containsExactlyInAnyOrder(entity1.getId(), entity2.getId());
    }

    @Test
    void shouldSearchReservationsByRoomId() {
        ReservationEntity entity1 =
                saveReservation(3L, 5L, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, 5L, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, 6L, 0, 7, ReservationStatus.PENDING);

        entityManager.flush();
        entityManager.clear();

        Page<ReservationEntity> result = repository.searchByFilter(
                5L,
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
        ReservationEntity entity1 =
                saveReservation(3L, 5L, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, 5L, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, 6L, 0, 7, ReservationStatus.PENDING);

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
        ReservationEntity entity1 =
                saveReservation(3L, 5L, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, 5L, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, 6L, 0, 7, ReservationStatus.PENDING);

        entityManager.flush();
        entityManager.clear();

        Page<ReservationEntity> result = repository.searchByFilter(
                5L,
                3L,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).extracting(ReservationEntity::getId)
                .containsExactlyInAnyOrder(entity1.getId());

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void shouldReturnAllReservationsWhenFiltersAreNull() {
        ReservationEntity entity1 =
                saveReservation(3L, 5L, 0, 4, ReservationStatus.APPROVED);

        ReservationEntity entity2 =
                saveReservation(5L, 5L, 0, 3, ReservationStatus.APPROVED);

        ReservationEntity entity3 =
                saveReservation(3L, 6L, 0, 7, ReservationStatus.PENDING);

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

    private ReservationEntity saveReservation(
            Long userId,
            Long roomId,
            int startDayOffset,
            int endDayOffset,
            ReservationStatus status
    ) {
        LocalDate today = LocalDate.now();

        var entity = new ReservationEntity();
        entity.setUserId(userId);
        entity.setRoomId(roomId);
        entity.setStartDate(today.plusDays(startDayOffset));
        entity.setEndDate(today.plusDays(endDayOffset));
        entity.setStatus(status);

        return repository.save(entity);
    }*/
}


