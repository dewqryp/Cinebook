package org.dewqryp.cinebook.dto.response.booking;

import org.dewqryp.cinebook.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        String bookingNumber,
        Long screeningId,
        Long movieId,
        String movieTitle,
        Long hallId,
        String hallName,
        LocalDateTime screeningStartTime,
        LocalDateTime screeningEndTime,
        BigDecimal totalPrice,
        BookingStatus status,
        LocalDateTime expiresAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
