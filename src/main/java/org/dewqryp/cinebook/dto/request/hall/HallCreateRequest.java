package org.dewqryp.cinebook.dto.request.hall;

import jakarta.validation.constraints.*;


public record HallCreateRequest(@NotBlank @Size(min = 3, max = 100) String name, @NotNull @Min(1) @Max(300) Integer capacity, @NotNull @Positive Long cinemaId) {
}
