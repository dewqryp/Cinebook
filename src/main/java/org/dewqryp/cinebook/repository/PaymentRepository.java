package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment,Long> {
    List<Payment> findAllByBookingId(Long bookingId);
    Optional<Payment> findByTransactionId(String transactionId);
}
