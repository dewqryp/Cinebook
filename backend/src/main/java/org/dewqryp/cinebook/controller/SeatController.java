package org.dewqryp.cinebook.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.seat.SeatCreateRequest;
import org.dewqryp.cinebook.dto.request.seat.SeatUpdateRequest;
import org.dewqryp.cinebook.dto.response.seat.SeatResponse;
import org.dewqryp.cinebook.service.SeatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/seats")
@RequiredArgsConstructor
@Validated
public class SeatController {

    private final SeatService seatService;

    @PostMapping
    public ResponseEntity<SeatResponse> createSeat(@RequestBody @Valid SeatCreateRequest createRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(seatService.createSeat(createRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SeatResponse> getSeat(@PathVariable @Positive Long id){
        return ResponseEntity.ok(seatService.findSeatById(id));
    }

    @GetMapping
    public ResponseEntity<List<SeatResponse>> getAllSeats(){
        return ResponseEntity.ok(seatService.findAllSeats());
    }

    @GetMapping("/hall/{hallId}")
    public ResponseEntity<List<SeatResponse>> getAllSeatsByHallId(@PathVariable @Positive Long hallId){
        return ResponseEntity.ok(seatService.findAllSeatsByHallId(hallId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SeatResponse> updateSeat(@PathVariable @Positive Long id, @RequestBody @Valid SeatUpdateRequest updateRequest){
        return ResponseEntity.ok(seatService.updateSeat(id, updateRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeat(@PathVariable @Positive Long id){
        seatService.deleteSeat(id);
        return ResponseEntity.noContent().build();
    }


}
