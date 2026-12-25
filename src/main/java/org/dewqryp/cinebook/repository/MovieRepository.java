package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie,Long> {
}
