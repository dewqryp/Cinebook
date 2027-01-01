package org.dewqryp.cinebook.repository;

import jakarta.validation.constraints.Positive;
import org.dewqryp.cinebook.entity.ScreeningSeat;
import org.springframework.data.jpa.repository.EntityGraph;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ScreeningSeatRepository extends JpaRepository<ScreeningSeat,Long> {
    @Override
    @EntityGraph(attributePaths = {"screening", "seat"})
    Optional<ScreeningSeat> findById(Long id);

    @EntityGraph(attributePaths = {"screening", "seat"})
    List<ScreeningSeat> findAllByScreeningId(Long screeningId);

    boolean existsByScreeningIdAndSeatId(Long screeningId, Long seatId);

    boolean existsBySeatId(@Positive Long id);

    boolean existsByScreeningId(Long screeningId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select screeningSeat from ScreeningSeat screeningSeat where screeningSeat.id = :id")
    Optional<ScreeningSeat> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"screening", "seat"})
    @Query("select screeningSeat from ScreeningSeat screeningSeat where screeningSeat.id in :ids order by screeningSeat.id")
    List<ScreeningSeat> findAllByIdInForUpdate(@Param("ids") List<Long> ids);
}
