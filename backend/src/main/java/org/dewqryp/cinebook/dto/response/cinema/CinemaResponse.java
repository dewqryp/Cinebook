package org.dewqryp.cinebook.dto.response.cinema;

import java.time.LocalDateTime;

public record CinemaResponse(Long id, String name, String address, LocalDateTime createdAt) {
}
