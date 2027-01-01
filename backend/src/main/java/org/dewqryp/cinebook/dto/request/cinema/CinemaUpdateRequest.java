package org.dewqryp.cinebook.dto.request.cinema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CinemaUpdateRequest(
        @NotBlank @Size(min = 3, max = 100) String name,
        @NotBlank @Size(min = 3, max = 200) String address
) {
}
