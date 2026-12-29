package org.dewqryp.cinebook.dto.response.user;

import java.time.LocalDateTime;

public record UserResponse(Long id, String email, String firstName, String secondName,  LocalDateTime createdAt) {
}
