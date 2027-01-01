package org.dewqryp.cinebook.dto.response.screeningseat;

import org.dewqryp.cinebook.entity.ScreeningSeatStatus;

import java.time.LocalDateTime;

public record ScreeningSeatResponse(
        Long id,
        Long screeningId,
        Long seatId,
        Integer rowNumber,
        Integer seatNumber,
        ScreeningSeatStatus status,
        LocalDateTime createdAt
) {
}
