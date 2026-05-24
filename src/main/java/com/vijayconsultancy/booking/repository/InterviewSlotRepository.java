package com.vijayconsultancy.booking.repository;

import com.vijayconsultancy.booking.entity.InterviewSlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for InterviewSlot entity.
 * Uses Pessimistic Write lock to prevent concurrent bookings.
 */
@Repository
public interface InterviewSlotRepository extends JpaRepository<InterviewSlot, Long> {

    // ── Check if slot is already booked ──────────────────────────────────
    boolean existsBySlotDateAndSlotTimeAndStatus(
        LocalDate slotDate,
        LocalTime slotTime,
        InterviewSlot.SlotStatus status
    );

    // ── Find slot with PESSIMISTIC LOCK (prevents concurrent booking) ─────
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM InterviewSlot s WHERE s.slotDate = :date AND s.slotTime = :time")
    Optional<InterviewSlot> findBySlotDateAndSlotTimeWithLock(
        @Param("date") LocalDate date,
        @Param("time") LocalTime time
    );

    // ── Find slot without lock (for read queries) ─────────────────────────
    Optional<InterviewSlot> findBySlotDateAndSlotTime(LocalDate slotDate, LocalTime slotTime);

    // ── Get all slots ordered by date and time ────────────────────────────
    @Query("SELECT s FROM InterviewSlot s ORDER BY s.slotDate ASC, s.slotTime ASC")
    List<InterviewSlot> findAllOrderByDateAndTime();

    // ── Get available slots ───────────────────────────────────────────────
    @Query("SELECT s FROM InterviewSlot s WHERE s.status = 'AVAILABLE' ORDER BY s.slotDate ASC, s.slotTime ASC")
    List<InterviewSlot> findAvailableSlots();

    // ── Get booked slots ──────────────────────────────────────────────────
    @Query("SELECT s FROM InterviewSlot s WHERE s.status = 'BOOKED' ORDER BY s.slotDate ASC, s.slotTime ASC")
    List<InterviewSlot> findBookedSlots();

    // ── Find by status ────────────────────────────────────────────────────
    List<InterviewSlot> findByStatus(InterviewSlot.SlotStatus status);

    // ── Find by date ──────────────────────────────────────────────────────
    List<InterviewSlot> findBySlotDateOrderBySlotTimeAsc(LocalDate slotDate);

    // ── Count by status ───────────────────────────────────────────────────
    long countByStatus(InterviewSlot.SlotStatus status);
}
