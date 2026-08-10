package com.example.demo.reservation.mapper;

import com.example.demo.reservation.dto.Reservation;
import com.example.demo.reservation.entity.ReservationEntity;
import com.example.demo.room.mapper.RoomMapper;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {
    private final RoomMapper roomMapper;

    public ReservationMapper(RoomMapper roomMapper) {
        this.roomMapper = roomMapper;
    }

    public Reservation toDomain(
            ReservationEntity reservationEntity
    ) {
        return  new Reservation(
                reservationEntity.getId(),
                reservationEntity.getUserId(),
                roomMapper.toDomain(reservationEntity.getRoom()),
                reservationEntity.getStartDate(),
                reservationEntity.getEndDate(),
                reservationEntity.getStatus()
        );
    }
}
