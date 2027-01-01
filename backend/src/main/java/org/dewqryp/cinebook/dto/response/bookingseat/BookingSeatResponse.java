package org.dewqryp.cinebook.dto.response.bookingseat;

import org.dewqryp.cinebook.entity.ScreeningSeatStatus;

import java.time.LocalDateTime;

public record BookingSeatResponse(
        Long id,
        Long bookingId,
        Long screeningSeatId,
        Long seatId,
        Integer rowNumber,
        Integer seatNumber,
        ScreeningSeatStatus seatStatus,
        LocalDateTime createdAt
) {
}
