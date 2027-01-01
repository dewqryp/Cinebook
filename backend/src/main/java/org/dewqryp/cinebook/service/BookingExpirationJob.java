package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingExpirationJob {

    private final BookingService bookingService;

    @Scheduled(fixedDelayString = "${cinebook.booking-expiration-check-ms:30000}")
    public void expireOverdueBookings() {
        bookingService.expireOverdueBookings();
    }
}
