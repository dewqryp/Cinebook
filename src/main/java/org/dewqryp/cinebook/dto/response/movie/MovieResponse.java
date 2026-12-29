package org.dewqryp.cinebook.dto.response.movie;

import org.dewqryp.cinebook.entity.AgeRating;

import java.time.LocalDateTime;

public record MovieResponse(Long id, String title, String description, Integer durationMinutes, AgeRating ageRating, LocalDateTime createdAt) {
}
