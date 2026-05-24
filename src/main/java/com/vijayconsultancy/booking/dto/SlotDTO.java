package com.vijayconsultancy.booking.dto;

import com.vijayconsultancy.booking.entity.InterviewSlot;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Data Transfer Objects for Interview Slot Booking
 */
public class SlotDTO {

    // ── Book Slot Request ────────────────────────────────────────────────
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookSlotRequest {

        @NotBlank(message = "Candidate name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name must contain only letters and spaces")
        private String candidateName;

        @NotBlank(message = "Email address is required")
        @Email(message = "Please enter a valid email address")
        @Pattern(
            regexp = "^[a-zA-Z0-9._%+\\-]+@gmail\\.com$",
            message = "Only Gmail addresses are accepted (example@gmail.com)"
        )
        private String candidateEmail;

        @NotBlank(message = "Phone number is required")
        @Pattern(
            regexp = "^[6-9]\\d{9}$",
            message = "Please enter a valid 10-digit Indian mobile number"
        )
        private String candidatePhone;

        @NotNull(message = "Slot date is required")
        @FutureOrPresent(message = "Slot date cannot be in the past")
        private LocalDate slotDate;

        @NotNull(message = "Slot time is required")
        private LocalTime slotTime;

        @NotNull(message = "Round number is required")
        private InterviewSlot.RoundNumber roundNumber;
    }

    // ── Slot Response ─────────────────────────────────────────────────────
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SlotResponse {
        private Long id;
        private LocalDate slotDate;
        private LocalTime slotTime;
        private String roundNumber;
        private String roundDisplayName;
        private String status;
        private String candidateName;
        private String candidateEmail;
        private String candidatePhone;
        private LocalDateTime bookedAt;
        private LocalDateTime createdAt;

        public static SlotResponse from(InterviewSlot slot) {
            return SlotResponse.builder()
                .id(slot.getId())
                .slotDate(slot.getSlotDate())
                .slotTime(slot.getSlotTime())
                .roundNumber(slot.getRoundNumber().name())
                .roundDisplayName(slot.getRoundNumber().getDisplayName())
                .status(slot.getStatus().name())
                .candidateName(slot.getStatus() == InterviewSlot.SlotStatus.BOOKED ? slot.getCandidateName() : null)
                .candidateEmail(slot.getStatus() == InterviewSlot.SlotStatus.BOOKED ? slot.getCandidateEmail() : null)
                .candidatePhone(slot.getStatus() == InterviewSlot.SlotStatus.BOOKED ? slot.getCandidatePhone() : null)
                .bookedAt(slot.getBookedAt())
                .createdAt(slot.getCreatedAt())
                .build();
        }
    }

    // ── API Response Wrapper ──────────────────────────────────────────────
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private String errorCode;

        public static <T> ApiResponse<T> success(String message, T data) {
            return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
        }

        public static <T> ApiResponse<T> error(String message, String errorCode) {
            return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .build();
        }
    }
}
