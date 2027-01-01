package org.dewqryp.cinebook.dto.response.payment;

import org.dewqryp.cinebook.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long bookingId,
        BigDecimal amount,
        PaymentStatus status,
        String transactionId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
