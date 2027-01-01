package org.dewqryp.cinebook.dto.request.screening;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ScreeningRequest(
        @NotNull @Positive Long movieId,
        @NotNull @Positive Long hallId,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime,
        @NotNull @DecimalMin("1.00") @DecimalMax("500.00") @Digits(integer = 3, fraction = 2) BigDecimal price
) {
}
