package org.dewqryp.cinebook.dto.request.seat;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SeatCreateRequest(
        @Min(1) @Max(50) @NotNull Integer rowNumber,
        @Min(1) @Max(100) @NotNull Integer seatNumber,
        @Positive @NotNull Long hallId
)
{
}
