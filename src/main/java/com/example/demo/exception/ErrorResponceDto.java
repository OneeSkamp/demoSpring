package com.example.demo.exception;

import java.time.LocalDateTime;

public record ErrorResponceDto(
        String message,
        String detailedMessage,
        LocalDateTime errorTime
) {

}
