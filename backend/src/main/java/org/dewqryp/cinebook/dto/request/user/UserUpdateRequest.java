package org.dewqryp.cinebook.dto.request.user;

import jakarta.validation.constraints.NotBlank;

public record UserUpdateRequest(@NotBlank String firstName, @NotBlank String secondName) {
}
