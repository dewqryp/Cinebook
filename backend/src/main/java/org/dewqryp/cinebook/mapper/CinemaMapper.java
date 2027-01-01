package org.dewqryp.cinebook.mapper;

import org.dewqryp.cinebook.dto.request.cinema.CinemaCreateRequest;
import org.dewqryp.cinebook.dto.request.cinema.CinemaUpdateRequest;
import org.dewqryp.cinebook.dto.request.movie.MovieCreateRequest;
import org.dewqryp.cinebook.dto.request.movie.MovieUpdateRequest;
import org.dewqryp.cinebook.dto.response.cinema.CinemaResponse;
import org.dewqryp.cinebook.dto.response.movie.MovieResponse;
import org.dewqryp.cinebook.entity.Cinema;
import org.dewqryp.cinebook.entity.Movie;

public class CinemaMapper {
    private CinemaMapper() {
    }

    public static CinemaResponse toCinemaResponse(Cinema cinema) {
        return new CinemaResponse(
                cinema.getId(),
                cinema.getName(),
                cinema.getAddress(),
                cinema.getCreatedAt()
        );
    }

    public static Cinema toCinema(CinemaCreateRequest request) {
        return new Cinema(
                request.name().trim(),
                request.address()
        );
    }

    public static void updateCinema(Cinema cinema, CinemaUpdateRequest request) {
        cinema.setName(request.name().trim());
        cinema.setAddress(request.address());
    }
}
