package org.dewqryp.cinebook.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.cinema.CinemaCreateRequest;
import org.dewqryp.cinebook.dto.request.cinema.CinemaUpdateRequest;
import org.dewqryp.cinebook.dto.response.cinema.CinemaResponse;
import org.dewqryp.cinebook.service.CinemaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cinemas")
@RequiredArgsConstructor
public class CinemaController {

    private final CinemaService cinemaService;

    @PostMapping
    public ResponseEntity<CinemaResponse> addCinema(@RequestBody @Valid CinemaCreateRequest cinemaCreateRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cinemaService.createCinema(cinemaCreateRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CinemaResponse> getCinemaById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(cinemaService.findCinemaById(id));
    }

    @GetMapping
    public ResponseEntity<List<CinemaResponse>> getAllCinemas() {
        return ResponseEntity.ok(cinemaService.findAllCinemas());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CinemaResponse> updateCinema(@PathVariable @Positive Long id, @RequestBody @Valid CinemaUpdateRequest cinemaUpdateRequest) {
        return ResponseEntity.ok(cinemaService.updateCinema(cinemaUpdateRequest, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCinema(@PathVariable @Positive Long id) {
        cinemaService.deleteCinema(id);
        return ResponseEntity.noContent().build();
    }
}
