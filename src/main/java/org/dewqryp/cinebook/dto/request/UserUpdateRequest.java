package org.dewqryp.cinebook.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UserUpdateRequest(@NotBlank String firstName, @NotBlank String secondName) {
}
