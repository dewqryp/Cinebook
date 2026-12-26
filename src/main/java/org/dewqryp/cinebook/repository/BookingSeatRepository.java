package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.BookingSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingSeatRepository extends JpaRepository<BookingSeat,Long> {
    List<BookingSeat> findAllByBookingId(Long bookingId);
}
