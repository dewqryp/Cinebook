package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment,Long> {
}
