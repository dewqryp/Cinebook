package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.movie.MovieCreateRequest;
import org.dewqryp.cinebook.dto.request.movie.MovieUpdateRequest;
import org.dewqryp.cinebook.dto.response.movie.MovieResponse;
import org.dewqryp.cinebook.entity.AgeRating;
import org.dewqryp.cinebook.entity.Movie;
import org.dewqryp.cinebook.exception.MovieHasScreeningsException;
import org.dewqryp.cinebook.exception.MovieNotFoundException;
import org.dewqryp.cinebook.repository.MovieRepository;
import org.dewqryp.cinebook.repository.ScreeningRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;
    @Mock
    private ScreeningRepository screeningRepository;
    @InjectMocks
    private MovieService movieService;

    private Movie movie;

    @BeforeEach
    void setUp() {
        movie = new Movie("Original title", "Original description", 120, AgeRating.PG_13);
        ReflectionTestUtils.setField(movie, "id", 1L);
    }

    @Test
    void createsMovieFromValidatedRequest() {
        MovieCreateRequest request = new MovieCreateRequest(
                "New title", "Description", 100, AgeRating.R);
        when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> {
            Movie saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 2L);
            return saved;
        });

        MovieResponse response = movieService.createMovie(request);

        assertEquals(2L, response.id());
        assertEquals("New title", response.title());
        assertEquals(100, response.durationMinutes());
        verify(movieRepository).save(argThat(saved ->
                saved.getTitle().equals("New title") && saved.getAgeRating() == AgeRating.R));
        verifyNoInteractions(screeningRepository);
    }

    @Test
    void returnsMovieById() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        assertEquals("Original title", movieService.findMovieById(1L).title());
    }

    @Test
    void rejectsUnknownMovieId() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.findMovieById(99L));
    }

    @Test
    void returnsEmptyMovieCollection() {
        when(movieRepository.findAll()).thenReturn(List.of());

        assertTrue(movieService.findAllMovies().isEmpty());
    }

    @Test
    void searchesTitlesIgnoringCaseAtRepositoryBoundary() {
        when(movieRepository.findAllByTitleContainingIgnoreCase("star")).thenReturn(List.of(movie));

        assertEquals(List.of("Original title"),
                movieService.searchByTitle("star").stream().map(MovieResponse::title).toList());

        verify(movieRepository).findAllByTitleContainingIgnoreCase("star");
    }

    @Test
    void updatesExistingMovie() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(movieRepository.save(movie)).thenReturn(movie);

        MovieResponse response = movieService.updateMovie(
                new MovieUpdateRequest("Updated", "Updated description", 90, AgeRating.PG), 1L);

        assertEquals("Updated", response.title());
        assertEquals(90, response.durationMinutes());
        verify(movieRepository).save(movie);
    }

    @Test
    void doesNotSaveWhenUpdatingMissingMovie() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.updateMovie(
                new MovieUpdateRequest("Updated", null, 90, AgeRating.PG), 99L));

        verify(movieRepository, never()).save(any(Movie.class));
    }

    @Test
    void deletesMovieWithoutScreenings() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(screeningRepository.existsByMovieId(1L)).thenReturn(false);

        movieService.deleteById(1L);

        verify(movieRepository).delete(movie);
    }

    @Test
    void preventsDeletingMovieWithScreenings() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(screeningRepository.existsByMovieId(1L)).thenReturn(true);

        assertThrows(MovieHasScreeningsException.class, () -> movieService.deleteById(1L));

        verify(movieRepository, never()).delete(any(Movie.class));
    }

    @Test
    void doesNotCheckScreeningsWhenMovieIsMissing() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.deleteById(99L));

        verifyNoInteractions(screeningRepository);
        verify(movieRepository, never()).delete(any(Movie.class));
    }
}
