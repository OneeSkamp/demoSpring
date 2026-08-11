package com.example.demo.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(Exception ex) {
        log.error("Internal server error", ex);

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", ex);
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleReservationNotFound(ReservationNotFoundException ex) {
        log.info(ex.getMessage());

        return buildResponse(HttpStatus.NOT_FOUND, "Reservation not found", ex);
    }

    @ExceptionHandler(RoomAlreadyReservedException.class)
    public ResponseEntity<ErrorResponseDto> handleAlreadyReserved(RoomAlreadyReservedException ex) {
       log.info(ex.getMessage());

        return buildResponse(HttpStatus.CONFLICT, "Room already reserved", ex);
    }

    @ExceptionHandler(RoomNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleRoomNotFound(RoomNotFoundException ex) {
        log.info(ex.getMessage());

        return buildResponse(HttpStatus.NOT_FOUND, "Room not found", ex);
    }

    @ExceptionHandler(ReservationModificationNotAllowedException.class)
    public ResponseEntity<ErrorResponseDto> handleModificationNotAllowed(
            ReservationModificationNotAllowedException ex
    ) {
        log.info(ex.getMessage());

        return buildResponse(HttpStatus.NOT_MODIFIED, "Modification not allowed", ex);
    }

    @ExceptionHandler(InvalidReservationPeriodException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidReservationPeriod(
            InvalidReservationPeriodException ex
    ) {
        log.info(ex.getMessage());

        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid reservation period", ex);
    }

    @ExceptionHandler(exception = {IllegalArgumentException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponseDto> handleBadRequest(Exception ex) {
        log.info(ex.getMessage());

        return buildResponse(HttpStatus.BAD_REQUEST, "Bad request", ex);
    }

    private ResponseEntity<ErrorResponseDto> buildResponse(HttpStatus status, String error, Exception ex) {
        return ResponseEntity.status(status).body(new ErrorResponseDto(error, ex.getMessage(), LocalDateTime.now()));
    }
}
