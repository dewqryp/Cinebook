package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Screening;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface ScreeningRepository extends JpaRepository<Screening,Long> {
    boolean existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThan(Long hallId, LocalDateTime endTime, LocalDateTime startTime);

    boolean existsByHallId(Long hallId);
}
