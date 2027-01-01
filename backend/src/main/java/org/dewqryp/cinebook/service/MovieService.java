package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.movie.MovieCreateRequest;
import org.dewqryp.cinebook.dto.request.movie.MovieUpdateRequest;
import org.dewqryp.cinebook.dto.response.movie.MovieResponse;
import org.dewqryp.cinebook.entity.Movie;
import org.dewqryp.cinebook.exception.MovieHasScreeningsException;
import org.dewqryp.cinebook.exception.MovieNotFoundException;
import org.dewqryp.cinebook.mapper.MovieMapper;
import org.dewqryp.cinebook.repository.MovieRepository;
import org.dewqryp.cinebook.repository.ScreeningRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieService {

    private final MovieRepository movieRepository;
    private final ScreeningRepository screeningRepository;

    @Transactional
    public MovieResponse createMovie(MovieCreateRequest movie) {
        Movie savedMovie = movieRepository.save(MovieMapper.toMovie(movie));
        return MovieMapper.toMovieResponse(savedMovie);
    }

    public MovieResponse findMovieById(Long id) {
        return MovieMapper.toMovieResponse(movieRepository.findById(id).orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + id)));
    }

    public List<MovieResponse> findAllMovies() {
        return movieRepository.findAll().stream().map(MovieMapper::toMovieResponse).toList();
    }

    public List<MovieResponse> searchByTitle(String title) {
        return movieRepository.findAllByTitleContainingIgnoreCase(title).stream().map(MovieMapper::toMovieResponse).toList();
    }

    @Transactional
    public MovieResponse updateMovie(MovieUpdateRequest movieUpdateRequest, Long id) {
        Movie movie = movieRepository.findById(id).orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + id));
        MovieMapper.updateMovie(movie, movieUpdateRequest);
        return MovieMapper.toMovieResponse(movieRepository.save(movie));
    }

    @Transactional
    public void deleteById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + id));
        if (screeningRepository.existsByMovieId(id)) {
            throw new MovieHasScreeningsException("Cannot delete a movie with existing screenings");
        }
        movieRepository.delete(movie);
    }
}
