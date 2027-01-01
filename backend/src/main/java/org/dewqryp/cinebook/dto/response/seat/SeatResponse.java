package org.dewqryp.cinebook.dto.response.seat;



import java.time.LocalDateTime;

public record SeatResponse(Long id, Integer rowNumber, Integer seatNumber, Long hallId, LocalDateTime createdAt) {
}
