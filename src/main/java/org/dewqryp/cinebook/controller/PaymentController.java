package org.dewqryp.cinebook.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.payment.PaymentCreateRequest;
import org.dewqryp.cinebook.dto.response.payment.PaymentResponse;
import org.dewqryp.cinebook.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> create(
            Principal principal,
            @RequestBody @Valid PaymentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.create(principal.getName(), request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getById(Principal principal, @PathVariable @Positive Long id) {
        return ResponseEntity.ok(paymentService.findById(principal.getName(), id));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<PaymentResponse>> getByBooking(
            Principal principal,
            @PathVariable @Positive Long bookingId) {
        return ResponseEntity.ok(paymentService.findAllByBookingId(principal.getName(), bookingId));
    }
}
