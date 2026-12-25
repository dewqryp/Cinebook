package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking,Long> {
}
