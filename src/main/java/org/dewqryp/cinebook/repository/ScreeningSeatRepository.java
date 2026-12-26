package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.ScreeningSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScreeningSeatRepository extends JpaRepository<ScreeningSeat,Long> {
    List<ScreeningSeat> findAllByScreeningId(Long screeningId);
}
