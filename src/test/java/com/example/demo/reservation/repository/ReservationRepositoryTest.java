package com.example.demo.reservation.repository;
import com.example.demo.reservation.entity.ReservationEntity;
import com.example.demo.reservation.enums.ReservationStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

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
    void saveTest() {
        var reservationEntity = new ReservationEntity();
        reservationEntity.setUserId(3L);
        reservationEntity.setRoomId(5L);
        reservationEntity.setStartDate(LocalDate.now());
        reservationEntity.setEndDate(LocalDate.now().plusDays(3));
        reservationEntity.setStatus(ReservationStatus.PENDING);

        ReservationEntity entity = repository.save(reservationEntity);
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
    void findConflictReservationsTest() {
        var reservationEntity1 = new ReservationEntity();
        reservationEntity1.setUserId(3L);
        reservationEntity1.setRoomId(5L);
        reservationEntity1.setStartDate(LocalDate.now().plusDays(2));
        reservationEntity1.setEndDate(LocalDate.now().plusDays(4));
        reservationEntity1.setStatus(ReservationStatus.APPROVED);
        ReservationEntity entity1 = repository.save(reservationEntity1);

        var reservationEntity2 = new ReservationEntity();
        reservationEntity2.setUserId(3L);
        reservationEntity2.setRoomId(5L);
        reservationEntity2.setStartDate(LocalDate.now());
        reservationEntity2.setEndDate(LocalDate.now().plusDays(3));
        reservationEntity2.setStatus(ReservationStatus.APPROVED);
        ReservationEntity entity2 = repository.save(reservationEntity2);

        var reservationEntity3 = new ReservationEntity();
        reservationEntity3.setUserId(3L);
        reservationEntity3.setRoomId(5L);
        reservationEntity3.setStartDate(LocalDate.now().plusDays(5));
        reservationEntity3.setEndDate(LocalDate.now().plusDays(7));
        reservationEntity3.setStatus(ReservationStatus.PENDING);
        repository.save(reservationEntity3);

        var conflicts = repository.findConflictReservations(
                entity1.getRoomId(),
                entity1.getStartDate(),
                entity1.getEndDate(),
                entity1.getStatus()
        );

        assertThat(conflicts).contains(entity1.getId(), entity2.getId());
    }
}
