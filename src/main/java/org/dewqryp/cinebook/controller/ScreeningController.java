package org.dewqryp.cinebook.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.screening.ScreeningRequest;
import org.dewqryp.cinebook.dto.response.screening.ScreeningResponse;
import org.dewqryp.cinebook.service.ScreeningService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/screenings")
@RequiredArgsConstructor
public class ScreeningController {

    private final ScreeningService screeningService;

    @PostMapping
    public ResponseEntity<ScreeningResponse> create(@RequestBody @Valid ScreeningRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(screeningService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScreeningResponse> getById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(screeningService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<ScreeningResponse>> getAll() {
        return ResponseEntity.ok(screeningService.findAll());
    }

    @GetMapping("/hall/{hallId}")
    public ResponseEntity<List<ScreeningResponse>> getByHall(@PathVariable @Positive Long hallId) {
        return ResponseEntity.ok(screeningService.findAllByHallId(hallId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ScreeningResponse> update(
            @PathVariable @Positive Long id,
            @RequestBody @Valid ScreeningRequest request) {
        return ResponseEntity.ok(screeningService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        screeningService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
