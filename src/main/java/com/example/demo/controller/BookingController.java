package com.example.demo.controller;

import com.example.demo.dto.BookingRequest;
import com.example.demo.model.Booking;
import com.example.demo.service.BookingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Tag(name = "Booking Management", description = "APIs for managing guest bookings.")
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Operation(
            summary = "Book a room",
            description = "Allows guest to book room as per their desired dates and space requirements.."
        )
    @PostMapping
    public Booking bookRoom(@RequestBody BookingRequest request) {
        return bookingService.bookRoom(
                request.getUserId(),
                request.getRoomId(),
                request.getCheckIn(),
                request.getCheckOut(),
                request.getPaymentMethod()
        );
    }

    @Operation(
            summary = "Check bookings agains a user",
            description = "Allows you to fetch bookings against a user"
        )
    @GetMapping("/user/{userId}")
    public List<Booking> getBookingsByUser(@PathVariable Long userId) {
        return bookingService.findByUser(userId);
    }
    
    @Operation(
            summary = "Releae Expired Bookings",
            description = "Release rooms upon checkout dates."
        )
    @PostMapping("/release")
    public String releaseExpiredBookings() {
        bookingService.releaseExpiredBookings();
        return "Released expired bookings and updated room availability.";
    }
    
    
}
