package com.example.demo.exception;

public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException(Long id) {
        super("Room with id " + id + " not found");
    }
}
