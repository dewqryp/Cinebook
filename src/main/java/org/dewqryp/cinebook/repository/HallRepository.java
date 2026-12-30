package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Hall;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HallRepository extends JpaRepository<Hall,Long> {
    List<Hall> findAllByCinemaId(Long cinemaId);
    boolean existsByCinemaId(Long cinemaId);
    boolean existsByCinemaIdAndNameIgnoreCase(Long cinemaId, String name);
    boolean existsByCinemaIdAndNameIgnoreCaseAndIdNot(Long cinemaId, String name, Long id);
}
