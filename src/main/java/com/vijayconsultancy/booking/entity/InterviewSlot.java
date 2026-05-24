package com.vijayconsultancy.booking.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * InterviewSlot Entity
 * Represents an interview slot that can be available or booked.
 * UNIQUE constraint on (slot_date, slot_time) prevents double booking.
 */
@Entity
@Table(
    name = "interview_slots",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_slot_date_time",
            columnNames = {"slot_date", "slot_time"}
        )
    },
    indexes = {
        @Index(name = "idx_slot_date", columnList = "slot_date"),
        @Index(name = "idx_slot_status", columnList = "status"),
        @Index(name = "idx_candidate_email", columnList = "candidate_email")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Slot Information ────────────────────────────────────────────
    @Column(name = "slot_date", nullable = false)
    private LocalDate slotDate;

    @Column(name = "slot_time", nullable = false)
    private LocalTime slotTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "round_number", nullable = false, length = 20)
    private RoundNumber roundNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private SlotStatus status = SlotStatus.AVAILABLE;

    // ── Candidate Information (filled on booking) ────────────────────
    @Column(name = "candidate_name", length = 100)
    private String candidateName;

    @Column(name = "candidate_email", length = 150)
    private String candidateEmail;

    @Column(name = "candidate_phone", length = 15)
    private String candidatePhone;

    // ── Audit Fields ─────────────────────────────────────────────────
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "booked_at")
    private LocalDateTime bookedAt;

    // ── Version for Optimistic Locking ───────────────────────────────
    @Version
    @Column(name = "version")
    private Long version;

    // ── Enums ─────────────────────────────────────────────────────────
    public enum SlotStatus {
        AVAILABLE, BOOKED
    }

    public enum RoundNumber {
        ROUND_1("Round 1"),
        ROUND_2("Round 2"),
        FINAL_ROUND("Final Round");

        private final String displayName;

        RoundNumber(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
