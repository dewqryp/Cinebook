package org.dewqryp.cinebook.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.screeningseat.ScreeningSeatCreateRequest;
import org.dewqryp.cinebook.dto.response.screeningseat.ScreeningSeatResponse;
import org.dewqryp.cinebook.service.ScreeningSeatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/screening-seats")
@RequiredArgsConstructor
public class ScreeningSeatController {

    private final ScreeningSeatService screeningSeatService;

    @PostMapping
    public ResponseEntity<ScreeningSeatResponse> create(@RequestBody @Valid ScreeningSeatCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(screeningSeatService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScreeningSeatResponse> getById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(screeningSeatService.findById(id));
    }

    @GetMapping("/screening/{screeningId}")
    public ResponseEntity<List<ScreeningSeatResponse>> getByScreening(
            @PathVariable @Positive Long screeningId) {
        return ResponseEntity.ok(screeningSeatService.findAllByScreeningId(screeningId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        screeningSeatService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
