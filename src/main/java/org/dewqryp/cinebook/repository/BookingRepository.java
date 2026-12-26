package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Booking;
import org.dewqryp.cinebook.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking,Long> {
    List<Booking> findAllByUserId(Long userId);
    List<Booking> findAllByStatusAndExpiresAtLessThanEqual(BookingStatus status, LocalDateTime now);
}
