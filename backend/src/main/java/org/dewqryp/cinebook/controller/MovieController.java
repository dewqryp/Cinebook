package org.dewqryp.cinebook.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.movie.MovieCreateRequest;
import org.dewqryp.cinebook.dto.request.movie.MovieUpdateRequest;
import org.dewqryp.cinebook.dto.response.movie.MovieResponse;
import org.dewqryp.cinebook.service.MovieService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @PostMapping
    public ResponseEntity<MovieResponse> addMovie(@RequestBody @Valid MovieCreateRequest movieCreateRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.createMovie(movieCreateRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovie(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(movieService.findMovieById(id));
    }

    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        return ResponseEntity.ok(movieService.findAllMovies());
    }

    @GetMapping("/search")
    public ResponseEntity<List<MovieResponse>> searchMovies(@RequestParam String title) {
        return ResponseEntity.ok(movieService.searchByTitle(title));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> updateMovie(@PathVariable @Positive Long id, @RequestBody @Valid MovieUpdateRequest movieUpdateRequest) {
        return ResponseEntity.ok(movieService.updateMovie(movieUpdateRequest, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable @Positive Long id) {
        movieService.deleteById(id);
        return ResponseEntity.noContent().build();
    }





}
