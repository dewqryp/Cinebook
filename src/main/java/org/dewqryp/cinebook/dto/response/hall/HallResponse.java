package org.dewqryp.cinebook.dto.response.hall;

import java.time.LocalDateTime;

public record HallResponse(Long id, String name, Integer capacity, Long cinemaId, LocalDateTime createdAt) {
}
