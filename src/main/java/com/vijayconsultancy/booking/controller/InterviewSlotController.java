package com.vijayconsultancy.booking.controller;

import com.vijayconsultancy.booking.dto.SlotDTO;
import com.vijayconsultancy.booking.service.InterviewSlotService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for Interview Slot Booking APIs.
 * All endpoints are under /api/slots
 */
@RestController
@RequestMapping("/api/slots")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "https://vijay-consultancy.vercel.app"})
public class InterviewSlotController {

    private static final Logger logger = LoggerFactory.getLogger(InterviewSlotController.class);

    private final InterviewSlotService slotService;

    public InterviewSlotController(InterviewSlotService slotService) {
        this.slotService = slotService;
    }

    /**
     * POST /api/slots/book
     * Book an interview slot for a candidate.
     */
    @PostMapping("/book")
    public ResponseEntity<SlotDTO.ApiResponse<SlotDTO.SlotResponse>> bookSlot(
            @Valid @RequestBody SlotDTO.BookSlotRequest request) {
        logger.info("Received booking request for: {}", request.getCandidateEmail());
        SlotDTO.SlotResponse response = slotService.bookSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SlotDTO.ApiResponse.success(
                "🎉 Slot booked successfully! A confirmation email has been sent to " + request.getCandidateEmail(),
                response
            ));
    }

    /**
     * GET /api/slots
     * Get all slots (available + booked).
     */
    @GetMapping
    public ResponseEntity<SlotDTO.ApiResponse<List<SlotDTO.SlotResponse>>> getAllSlots() {
        List<SlotDTO.SlotResponse> slots = slotService.getAllSlots();
        return ResponseEntity.ok(SlotDTO.ApiResponse.success("Slots retrieved successfully", slots));
    }

    /**
     * GET /api/slots/available
     * Get only available slots.
     */
    @GetMapping("/available")
    public ResponseEntity<SlotDTO.ApiResponse<List<SlotDTO.SlotResponse>>> getAvailableSlots() {
        List<SlotDTO.SlotResponse> slots = slotService.getAvailableSlots();
        return ResponseEntity.ok(SlotDTO.ApiResponse.success("Available slots retrieved", slots));
    }

    /**
     * GET /api/slots/booked
     * Get only booked slots.
     */
    @GetMapping("/booked")
    public ResponseEntity<SlotDTO.ApiResponse<List<SlotDTO.SlotResponse>>> getBookedSlots() {
        List<SlotDTO.SlotResponse> slots = slotService.getBookedSlots();
        return ResponseEntity.ok(SlotDTO.ApiResponse.success("Booked slots retrieved", slots));
    }

    /**
     * GET /api/slots/by-date?date=2026-05-24
     * Get slots by a specific date.
     */
    @GetMapping("/by-date")
    public ResponseEntity<SlotDTO.ApiResponse<List<SlotDTO.SlotResponse>>> getSlotsByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<SlotDTO.SlotResponse> slots = slotService.getSlotsByDate(date);
        return ResponseEntity.ok(SlotDTO.ApiResponse.success("Slots for " + date, slots));
    }

    /**
     * GET /api/slots/check-availability?date=2026-05-24&time=10:00
     * Check if a slot is available before booking.
     */
    @GetMapping("/check-availability")
    public ResponseEntity<SlotDTO.ApiResponse<Boolean>> checkAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam String time) {
        boolean available = slotService.isSlotAvailable(date, time);
        String message = available ? "Slot is available" : "Slot is already booked";
        return ResponseEntity.ok(SlotDTO.ApiResponse.success(message, available));
    }

    /**
     * GET /api/slots/stats
     * Get slot statistics (total, booked, available).
     */
    @GetMapping("/stats")
    public ResponseEntity<SlotDTO.ApiResponse<Object>> getStats() {
        return ResponseEntity.ok(slotService.getStats());
    }

    /**
     * GET /api/slots/health
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<SlotDTO.ApiResponse<String>> health() {
        return ResponseEntity.ok(SlotDTO.ApiResponse.success("Interview Booking API is running! ✅", "OK"));
    }
}
