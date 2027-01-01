package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Payment;
import org.dewqryp.cinebook.entity.PaymentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment,Long> {
    @Override
    @EntityGraph(attributePaths = {"booking", "booking.user"})
    Optional<Payment> findById(Long id);

    @EntityGraph(attributePaths = {"booking", "booking.user"})
    List<Payment> findAllByBookingId(Long bookingId);

    boolean existsByBookingIdAndStatus(Long bookingId, PaymentStatus status);

    Optional<Payment> findByTransactionId(String transactionId);
}
