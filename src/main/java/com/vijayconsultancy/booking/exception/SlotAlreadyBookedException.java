package com.vijayconsultancy.booking.exception;

/**
 * Custom Exceptions for Interview Booking Application
 */

// ── Slot Already Booked Exception ─────────────────────────────────────────
public class SlotAlreadyBookedException extends RuntimeException {
    public SlotAlreadyBookedException(String message) {
        super(message);
    }
}
