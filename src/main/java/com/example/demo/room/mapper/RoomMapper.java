package com.example.demo.room.mapper;

import com.example.demo.room.dto.Room;
import com.example.demo.room.entity.RoomEntity;
import org.springframework.stereotype.Component;

@Component
public class RoomMapper {
    public Room toDomain(RoomEntity roomEntity) {
        return new Room(roomEntity.getId(), roomEntity.getName());
    }
}
