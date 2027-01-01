package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.request.movie.MovieCreateRequest;
import org.dewqryp.cinebook.dto.request.movie.MovieUpdateRequest;
import org.dewqryp.cinebook.dto.response.movie.MovieResponse;
import org.dewqryp.cinebook.entity.AgeRating;
import org.dewqryp.cinebook.exception.MovieHasScreeningsException;
import org.dewqryp.cinebook.exception.MovieNotFoundException;
import org.dewqryp.cinebook.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private MovieService movieService;

    private final MovieResponse response = new MovieResponse(
            1L, "Test title", "Description", 120, AgeRating.PG_13,
            LocalDateTime.of(2027, 1, 1, 9, 0));

    @Test
    void createsMovieAndReturnsCreatedResponse() throws Exception {
        MovieCreateRequest request = new MovieCreateRequest("Test title", "Description", 120, AgeRating.PG_13);
        when(movieService.createMovie(request)).thenReturn(response);

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test title"));

        verify(movieService).createMovie(request);
    }

    @Test
    void rejectsInvalidMovieWithoutCallingService() throws Exception {
        MovieCreateRequest invalid = new MovieCreateRequest("", null, 0, null);

        mockMvc.perform(post("/api/v1/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(movieService, never()).createMovie(any());
    }

    @Test
    void retrievesMovieById() throws Exception {
        when(movieService.findMovieById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ageRating").value("PG_13"));

        verify(movieService).findMovieById(1L);
    }

    @Test
    void mapsMissingMovieToNotFound() throws Exception {
        when(movieService.findMovieById(99L)).thenThrow(new MovieNotFoundException("Movie not found"));

        mockMvc.perform(get("/api/v1/movies/99"))
                .andExpect(status().isNotFound());

        verify(movieService).findMovieById(99L);
    }

    @Test
    void returnsEmptyMovieCollection() throws Exception {
        when(movieService.findAllMovies()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(movieService).findAllMovies();
    }

    @Test
    void searchesByTitle() throws Exception {
        when(movieService.searchByTitle("Test")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/movies/search").param("title", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test title"));

        verify(movieService).searchByTitle("Test");
    }

    @Test
    void updatesExistingMovie() throws Exception {
        MovieUpdateRequest request = new MovieUpdateRequest("Updated title", "Updated", 90, AgeRating.PG);
        when(movieService.updateMovie(request, 1L)).thenReturn(response);

        mockMvc.perform(put("/api/v1/movies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(movieService).updateMovie(request, 1L);
    }

    @Test
    void preventsDeletingMovieWithScreenings() throws Exception {
        doThrow(new MovieHasScreeningsException("Movie has screenings")).when(movieService).deleteById(1L);

        mockMvc.perform(delete("/api/v1/movies/1"))
                .andExpect(status().isConflict());

        verify(movieService).deleteById(1L);
    }

    @Test
    void deletesMovieWithNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/movies/1"))
                .andExpect(status().isNoContent());

        verify(movieService).deleteById(1L);
    }

    @Test
    void rejectsNonPositivePathIdWithoutCallingService() throws Exception {
        mockMvc.perform(get("/api/v1/movies/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(movieService);
    }
}
