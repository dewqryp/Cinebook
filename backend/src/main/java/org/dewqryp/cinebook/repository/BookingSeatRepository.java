package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.BookingSeat;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingSeatRepository extends JpaRepository<BookingSeat,Long> {
    @Override
    @EntityGraph(attributePaths = {"booking", "screeningSeat", "screeningSeat.seat"})
    Optional<BookingSeat> findById(Long id);

    @EntityGraph(attributePaths = {"booking", "screeningSeat", "screeningSeat.seat"})
    List<BookingSeat> findAllByBookingId(Long bookingId);

    boolean existsByScreeningSeatId(Long screeningSeatId);
}
