package com.vijayconsultancy.booking.service;

import com.vijayconsultancy.booking.dto.SlotDTO;
import com.vijayconsultancy.booking.email.EmailService;
import com.vijayconsultancy.booking.entity.InterviewSlot;
import com.vijayconsultancy.booking.exception.SlotAlreadyBookedException;
import com.vijayconsultancy.booking.exception.SlotNotFoundException;
import com.vijayconsultancy.booking.repository.InterviewSlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Interview Slot Booking business logic.
 * Handles slot validation, booking, and email notifications.
 */
@Service
public class InterviewSlotService {

    private static final Logger logger = LoggerFactory.getLogger(InterviewSlotService.class);

    private final InterviewSlotRepository slotRepository;
    private final EmailService emailService;

    public InterviewSlotService(InterviewSlotRepository slotRepository, EmailService emailService) {
        this.slotRepository = slotRepository;
        this.emailService = emailService;
    }

    /**
     * Book an interview slot.
     * Uses PESSIMISTIC WRITE lock to prevent concurrent booking of the same slot.
     *
     * @param request Booking request with candidate details and slot info
     * @return Booked slot response
     */
    @Transactional
    public SlotDTO.SlotResponse bookSlot(SlotDTO.BookSlotRequest request) {
        logger.info("Booking slot for candidate: {} | Date: {} | Time: {} | Round: {}",
            request.getCandidateName(), request.getSlotDate(), request.getSlotTime(), request.getRoundNumber());

        // 1. Validate: slot date must not be in the past
        if (request.getSlotDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot book a slot for a past date.");
        }

        // 2. Check if slot already exists and is BOOKED (with pessimistic lock)
        InterviewSlot existingSlot = slotRepository
            .findBySlotDateAndSlotTimeWithLock(request.getSlotDate(), request.getSlotTime())
            .orElse(null);

        if (existingSlot != null && existingSlot.getStatus() == InterviewSlot.SlotStatus.BOOKED) {
            logger.warn("Slot already booked: {} at {}", request.getSlotDate(), request.getSlotTime());
            throw new SlotAlreadyBookedException(
                "Selected slot is already booked. Please choose a different date or time."
            );
        }

        // 3. Create or update the slot
        InterviewSlot slot;
        if (existingSlot != null) {
            // Slot exists but is AVAILABLE — update it
            slot = existingSlot;
        } else {
            // New slot — create it
            slot = new InterviewSlot();
            slot.setSlotDate(request.getSlotDate());
            slot.setSlotTime(request.getSlotTime());
        }

        // 4. Set candidate details
        slot.setCandidateName(sanitize(request.getCandidateName()));
        slot.setCandidateEmail(request.getCandidateEmail().toLowerCase().trim());
        slot.setCandidatePhone(request.getCandidatePhone().trim());
        slot.setRoundNumber(request.getRoundNumber());
        slot.setStatus(InterviewSlot.SlotStatus.BOOKED);
        slot.setBookedAt(LocalDateTime.now());

        // 5. Save to database
        InterviewSlot savedSlot = slotRepository.save(slot);
        logger.info("Slot successfully booked with ID: {}", savedSlot.getId());

        // 6. Send confirmation email (async — won't block response)
        emailService.sendBookingConfirmationEmail(savedSlot);

        return SlotDTO.SlotResponse.from(savedSlot);
    }

    /**
     * Get all slots (available + booked), ordered by date and time.
     */
    @Transactional(readOnly = true)
    public List<SlotDTO.SlotResponse> getAllSlots() {
        return slotRepository.findAllOrderByDateAndTime()
            .stream()
            .map(SlotDTO.SlotResponse::from)
            .collect(Collectors.toList());
    }

    /**
     * Get available slots only.
     */
    @Transactional(readOnly = true)
    public List<SlotDTO.SlotResponse> getAvailableSlots() {
        return slotRepository.findAvailableSlots()
            .stream()
            .map(SlotDTO.SlotResponse::from)
            .collect(Collectors.toList());
    }

    /**
     * Get booked slots only.
     */
    @Transactional(readOnly = true)
    public List<SlotDTO.SlotResponse> getBookedSlots() {
        return slotRepository.findBookedSlots()
            .stream()
            .map(SlotDTO.SlotResponse::from)
            .collect(Collectors.toList());
    }

    /**
     * Get slots by a specific date.
     */
    @Transactional(readOnly = true)
    public List<SlotDTO.SlotResponse> getSlotsByDate(LocalDate date) {
        return slotRepository.findBySlotDateOrderBySlotTimeAsc(date)
            .stream()
            .map(SlotDTO.SlotResponse::from)
            .collect(Collectors.toList());
    }

    /**
     * Check if a slot is available.
     */
    @Transactional(readOnly = true)
    public boolean isSlotAvailable(LocalDate date, String time) {
        java.time.LocalTime slotTime = java.time.LocalTime.parse(time);
        return !slotRepository.existsBySlotDateAndSlotTimeAndStatus(
            date, slotTime, InterviewSlot.SlotStatus.BOOKED
        );
    }

    /**
     * Get slot statistics.
     */
    @Transactional(readOnly = true)
    public SlotDTO.ApiResponse<Object> getStats() {
        long total = slotRepository.count();
        long booked = slotRepository.countByStatus(InterviewSlot.SlotStatus.BOOKED);
        long available = slotRepository.countByStatus(InterviewSlot.SlotStatus.AVAILABLE);

        var stats = new java.util.HashMap<String, Long>();
        stats.put("total", total);
        stats.put("booked", booked);
        stats.put("available", available);

        return SlotDTO.ApiResponse.success("Slot statistics retrieved", stats);
    }

    // ── Input sanitization ────────────────────────────────────────────────
    private String sanitize(String input) {
        if (input == null) return null;
        return input.trim()
            .replaceAll("[<>\"'%;()&+]", ""); // Remove potentially harmful chars
    }
}
