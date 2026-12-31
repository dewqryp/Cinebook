package org.dewqryp.cinebook.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.hall.HallCreateRequest;
import org.dewqryp.cinebook.dto.request.hall.HallUpdateRequest;
import org.dewqryp.cinebook.dto.response.hall.HallResponse;
import org.dewqryp.cinebook.service.HallService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/halls")
@RequiredArgsConstructor
public class HallController {

    private final HallService hallService;

    @PostMapping
    public ResponseEntity<HallResponse> createHall(@Valid @RequestBody HallCreateRequest hallCreateRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(hallService.createHall(hallCreateRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HallResponse> getHallById(@PathVariable @Positive Long id){
        return ResponseEntity.ok(hallService.findHallById(id));
    }

    @GetMapping
    public ResponseEntity<List<HallResponse>> getAllHalls(){
        return ResponseEntity.ok(hallService.findAllHalls());
    }

    @GetMapping("/cinema/{cinemaId}")
    public ResponseEntity<List<HallResponse>> getHallsByCinemaId(@PathVariable @Positive Long cinemaId){
        return ResponseEntity.ok(hallService.findAllHallsByCinemaId(cinemaId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<HallResponse> updateHall(@PathVariable @Positive Long id, @Valid @RequestBody HallUpdateRequest hallUpdateRequest){
        return ResponseEntity.ok(hallService.updateHall(id, hallUpdateRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHall(@PathVariable @Positive Long id){
        hallService.deleteHall(id);
        return ResponseEntity.noContent().build();
    }



}
