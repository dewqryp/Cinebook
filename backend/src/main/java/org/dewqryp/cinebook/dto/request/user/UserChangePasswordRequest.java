package org.dewqryp.cinebook.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserChangePasswordRequest(@NotBlank @Size(min = 8, max = 100) String oldPassword, @NotBlank @Size(min = 8, max = 100) String newPassword) {
}
