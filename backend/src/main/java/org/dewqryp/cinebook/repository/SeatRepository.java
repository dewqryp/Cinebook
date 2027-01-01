package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat,Long> {
    List<Seat> findAllByHallIdOrderByRowNumberAscSeatNumberAsc(Long hallId);

    Long countByHallId(Long hallId);

    boolean existsByHallId(Long hallId);

    boolean existsByHallIdAndRowNumberAndSeatNumber(Long hallId, Integer rowNumber, Integer seatNumber);

    boolean existsByHallIdAndRowNumberAndSeatNumberAndIdNot(Long hallId, Integer rowNumber, Integer seatNumber, Long id);

    boolean existsByHallIdAndId(Long hallId, Long id);
}
