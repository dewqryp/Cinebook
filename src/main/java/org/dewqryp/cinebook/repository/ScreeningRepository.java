package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Screening;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ScreeningRepository extends JpaRepository<Screening,Long> {
    @Override
    @EntityGraph(attributePaths = {"movie", "hall"})
    List<Screening> findAll();

    @Override
    @EntityGraph(attributePaths = {"movie", "hall"})
    Optional<Screening> findById(Long id);

    @EntityGraph(attributePaths = {"movie", "hall"})
    List<Screening> findAllByHallId(Long hallId);

    boolean existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThan(Long hallId, LocalDateTime endTime, LocalDateTime startTime);

    boolean existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(Long hallId, LocalDateTime endTime, LocalDateTime startTime, Long id);

    boolean existsByHallId(Long hallId);

    boolean existsByMovieId(Long movieId);
}
