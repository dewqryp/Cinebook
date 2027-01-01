package org.dewqryp.cinebook.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.booking.BookingCreateRequest;
import org.dewqryp.cinebook.dto.response.booking.BookingResponse;
import org.dewqryp.cinebook.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> create(
            Principal principal,
            @RequestBody @Valid BookingCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(principal.getName(), request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getById(
            Principal principal,
            @PathVariable @Positive Long id) {
        return ResponseEntity.ok(bookingService.findById(principal.getName(), id));
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAll(Principal principal) {
        return ResponseEntity.ok(bookingService.findAll(principal.getName()));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancel(
            Principal principal,
            @PathVariable @Positive Long id) {
        return ResponseEntity.ok(bookingService.cancel(principal.getName(), id));
    }
}
