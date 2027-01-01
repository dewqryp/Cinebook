package org.dewqryp.cinebook.mapper;

import org.dewqryp.cinebook.dto.request.movie.MovieCreateRequest;
import org.dewqryp.cinebook.dto.request.movie.MovieUpdateRequest;
import org.dewqryp.cinebook.dto.response.movie.MovieResponse;
import org.dewqryp.cinebook.entity.Movie;

public class MovieMapper {
    private MovieMapper() {
    }

    public static MovieResponse toMovieResponse(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getDurationMinutes(),
                movie.getAgeRating(),
                movie.getCreatedAt()
        );
    }

    public static Movie toMovie(MovieCreateRequest request) {
        return new Movie(
                request.title(),
                request.description(),
                request.durationMinutes(),
                request.ageRating()
        );
    }

    public static void updateMovie(Movie movie, MovieUpdateRequest request) {
        movie.setTitle(request.title());
        movie.setDescription(request.description());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setAgeRating(request.ageRating());
    }
}
