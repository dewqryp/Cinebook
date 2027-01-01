package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.seat.SeatCreateRequest;
import org.dewqryp.cinebook.dto.request.seat.SeatUpdateRequest;
import org.dewqryp.cinebook.dto.response.seat.SeatResponse;
import org.dewqryp.cinebook.entity.Hall;
import org.dewqryp.cinebook.entity.Seat;
import org.dewqryp.cinebook.exception.HallNotFoundException;
import org.dewqryp.cinebook.exception.SeatHasDependenciesException;
import org.dewqryp.cinebook.exception.SeatNotFoundException;
import org.dewqryp.cinebook.exception.SeatWithThisPositionAlreadyExistsException;
import org.dewqryp.cinebook.mapper.SeatMapper;
import org.dewqryp.cinebook.repository.HallRepository;
import org.dewqryp.cinebook.repository.ScreeningSeatRepository;
import org.dewqryp.cinebook.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeatService {

    private final SeatRepository seatRepository;
    private final HallRepository hallRepository;
    private final ScreeningSeatRepository screeningSeatRepository;

    @Transactional
    public SeatResponse createSeat(SeatCreateRequest seatCreateRequest) {
        Hall hall = hallRepository.findById(seatCreateRequest.hallId()).orElseThrow(() -> new HallNotFoundException("Hall not found"));
        if(seatRepository.existsByHallIdAndRowNumberAndSeatNumber(hall.getId(), seatCreateRequest.rowNumber(), seatCreateRequest.seatNumber())){
            throw new SeatWithThisPositionAlreadyExistsException("Seat with this position already exists");
        }
        Seat seat = SeatMapper.toSeat(seatCreateRequest, hall);
        return SeatMapper.toSeatResponse(seatRepository.save(seat));
    }

    public SeatResponse findSeatById(Long id) {
        return SeatMapper.toSeatResponse(seatRepository.findById(id).orElseThrow(() -> new SeatNotFoundException("Seat not found")));
    }

    public List<SeatResponse> findAllSeats() {
        return seatRepository.findAll().stream().map(SeatMapper::toSeatResponse).toList();
    }

    public List<SeatResponse> findAllSeatsByHallId(Long hallId) {
        if(hallRepository.existsById(hallId)){
            return seatRepository.findAllByHallIdOrderByRowNumberAscSeatNumberAsc(hallId).stream().map(SeatMapper::toSeatResponse).toList();
        }
        else {
            throw new HallNotFoundException("Hall not found");
        }
    }

    @Transactional
    public SeatResponse updateSeat(Long id, SeatUpdateRequest seatUpdateRequest) {
        Seat seat = seatRepository.findById(id).orElseThrow(() -> new SeatNotFoundException("Seat not found"));

        boolean coordinatesChanged = !seat.getRowNumber().equals(seatUpdateRequest.rowNumber()) || !seat.getSeatNumber().equals(seatUpdateRequest.seatNumber());

        if (coordinatesChanged && seatRepository.existsByHallIdAndRowNumberAndSeatNumberAndIdNot(seat.getHall().getId(), seatUpdateRequest.rowNumber(), seatUpdateRequest.seatNumber(), id)) {
            throw new SeatWithThisPositionAlreadyExistsException("Seat with this position already exists");
        }

        if (coordinatesChanged && screeningSeatRepository.existsBySeatId(id)) {
            throw new SeatHasDependenciesException("Cannot change coordinates of a seat used in screenings");
        }

        SeatMapper.updateSeat(seat, seatUpdateRequest);

        return SeatMapper.toSeatResponse(seatRepository.save(seat));
    }

    @Transactional
    public void deleteSeat(Long id) {
        Seat seat = seatRepository.findById(id).orElseThrow(() -> new SeatNotFoundException("Seat not found"));
        if(screeningSeatRepository.existsBySeatId(id)){
            throw new SeatHasDependenciesException("Seat with this position already has dependencies");
        }
        seatRepository.delete(seat);
    }


}
