package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Hall;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HallRepository extends JpaRepository<Hall,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select hall from Hall hall where hall.id = :id")
    Optional<Hall> findByIdForUpdate(@Param("id") Long id);

    List<Hall> findAllByCinemaId(Long cinemaId);
    boolean existsByCinemaId(Long cinemaId);
    boolean existsByCinemaIdAndNameIgnoreCase(Long cinemaId, String name);
    boolean existsByCinemaIdAndNameIgnoreCaseAndIdNot(Long cinemaId, String name, Long id);
}
