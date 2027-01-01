package org.dewqryp.cinebook.dto.request.booking;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record BookingCreateRequest(
        @NotNull @Positive Long screeningId,
        @NotEmpty List<@NotNull @Positive Long> screeningSeatIds
) {
}
