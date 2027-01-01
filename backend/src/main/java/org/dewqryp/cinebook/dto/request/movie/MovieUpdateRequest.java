package org.dewqryp.cinebook.dto.request.movie;

import jakarta.validation.constraints.*;
import org.dewqryp.cinebook.entity.AgeRating;

public record MovieUpdateRequest(
        @NotBlank @Size(min = 1, max = 255) String title,
        @Size(max = 500) String description,
        @NotNull @Min(1) @Max(500) Integer durationMinutes,
        @NotNull AgeRating ageRating
) {
}
