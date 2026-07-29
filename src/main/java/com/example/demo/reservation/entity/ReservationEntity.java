package com.example.demo.reservation.entity;

import com.example.demo.reservation.enums.ReservationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;  // Импортируем аннотацию
import lombok.AllArgsConstructor; // Импортируем аннотацию
import java.time.LocalDate;

@Table(name = "reservations")
@Entity
@Getter
@Setter
@NoArgsConstructor  // <--- ВАЖНО: создает пустой конструктор для Hibernate
@AllArgsConstructor // <--- Создает конструктор со всеми полями (ручной снизу можно удалить)
public class ReservationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "room_id")
    private Long roomId;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private ReservationStatus status;
}
