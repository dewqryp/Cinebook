package org.dewqryp.cinebook.dto.response.screening;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ScreeningResponse(
        Long id,
        Long movieId,
        String movieTitle,
        Long hallId,
        String hallName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BigDecimal price,
        LocalDateTime createdAt
) {
}
