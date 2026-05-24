package com.vijayconsultancy.booking.exception;

import com.vijayconsultancy.booking.dto.SlotDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global Exception Handler
 * Catches all exceptions and returns meaningful error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ── Slot Already Booked ───────────────────────────────────────────────
    @ExceptionHandler(SlotAlreadyBookedException.class)
    public ResponseEntity<SlotDTO.ApiResponse<Void>> handleSlotAlreadyBooked(SlotAlreadyBookedException ex) {
        logger.warn("Slot already booked attempt: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(SlotDTO.ApiResponse.error(ex.getMessage(), "SLOT_ALREADY_BOOKED"));
    }

    // ── Slot Not Found ────────────────────────────────────────────────────
    @ExceptionHandler(SlotNotFoundException.class)
    public ResponseEntity<SlotDTO.ApiResponse<Void>> handleSlotNotFound(SlotNotFoundException ex) {
        logger.warn("Slot not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(SlotDTO.ApiResponse.error(ex.getMessage(), "SLOT_NOT_FOUND"));
    }

    // ── Validation Errors ─────────────────────────────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<SlotDTO.ApiResponse<Map<String, String>>> handleValidationErrors(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        logger.warn("Validation failed: {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(SlotDTO.ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Validation failed. Please check the input fields.")
                .data(errors)
                .errorCode("VALIDATION_ERROR")
                .build());
    }

    // ── Database Integrity Violation (Duplicate slot via race condition) ───
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<SlotDTO.ApiResponse<Void>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {
        logger.error("Data integrity violation: {}", ex.getMessage());
        if (ex.getMessage() != null && ex.getMessage().contains("uk_slot_date_time")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(SlotDTO.ApiResponse.error(
                    "Selected slot is already booked. Please choose a different time slot.",
                    "SLOT_ALREADY_BOOKED"
                ));
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(SlotDTO.ApiResponse.error("Data conflict occurred. Please try again.", "DATA_CONFLICT"));
    }

    // ── Optimistic Locking (Concurrent booking attempt) ───────────────────
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<SlotDTO.ApiResponse<Void>> handleOptimisticLocking(
            ObjectOptimisticLockingFailureException ex) {
        logger.warn("Concurrent booking attempt detected: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(SlotDTO.ApiResponse.error(
                "This slot was just booked by someone else. Please choose a different slot.",
                "CONCURRENT_BOOKING"
            ));
    }

    // ── Email Failure ─────────────────────────────────────────────────────
    @ExceptionHandler(EmailSendException.class)
    public ResponseEntity<SlotDTO.ApiResponse<Void>> handleEmailFailure(EmailSendException ex) {
        logger.error("Email sending failed: {}", ex.getMessage());
        // Booking was already done; email failure is non-critical
        return ResponseEntity.status(HttpStatus.OK)
            .body(SlotDTO.ApiResponse.error(
                "Booking confirmed, but email could not be sent. Please contact support.",
                "EMAIL_SEND_FAILED"
            ));
    }

    // ── Generic Exception ─────────────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<SlotDTO.ApiResponse<Void>> handleGenericException(Exception ex) {
        logger.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(SlotDTO.ApiResponse.error(
                "An unexpected error occurred. Please try again later.",
                "INTERNAL_SERVER_ERROR"
            ));
    }
}
