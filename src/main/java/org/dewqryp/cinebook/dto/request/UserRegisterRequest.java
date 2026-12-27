package org.dewqryp.cinebook.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRegisterRequest(@Email @NotBlank @Size(max = 255) String email, @NotBlank @Size(min = 8, max = 100) String password, @NotBlank String firstName, @NotBlank String secondName) {
}
