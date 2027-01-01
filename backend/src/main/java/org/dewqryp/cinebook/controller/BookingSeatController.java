package org.dewqryp.cinebook.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.response.bookingseat.BookingSeatResponse;
import org.dewqryp.cinebook.service.BookingSeatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/booking-seats")
@RequiredArgsConstructor
public class BookingSeatController {

    private final BookingSeatService bookingSeatService;

    @GetMapping("/{id}")
    public ResponseEntity<BookingSeatResponse> getById(
            Principal principal,
            @PathVariable @Positive Long id) {
        return ResponseEntity.ok(bookingSeatService.findById(principal.getName(), id));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<BookingSeatResponse>> getByBooking(
            Principal principal,
            @PathVariable @Positive Long bookingId) {
        return ResponseEntity.ok(bookingSeatService.findAllByBookingId(principal.getName(), bookingId));
    }
}
