package com.vijayconsultancy.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Vijay Consultancy - Interview Slot Booking Portal
 * Main Application Entry Point
 */
@SpringBootApplication
public class InterviewBookingApplication {

    private static final Logger logger = LoggerFactory.getLogger(InterviewBookingApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(InterviewBookingApplication.class, args);
        logger.info("====================================================");
        logger.info("  Vijay Consultancy - Interview Booking App Started  ");
        logger.info("  Backend running at: http://localhost:8080          ");
        logger.info("====================================================");
    }
}
