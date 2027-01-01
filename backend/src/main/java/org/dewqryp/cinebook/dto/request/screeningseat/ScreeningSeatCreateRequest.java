package org.dewqryp.cinebook.dto.request.screeningseat;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ScreeningSeatCreateRequest(
        @NotNull @Positive Long screeningId,
        @NotNull @Positive Long seatId
) {
}
