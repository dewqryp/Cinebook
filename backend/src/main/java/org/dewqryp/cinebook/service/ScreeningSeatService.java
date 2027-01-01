package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.screeningseat.ScreeningSeatCreateRequest;
import org.dewqryp.cinebook.dto.response.screeningseat.ScreeningSeatResponse;
import org.dewqryp.cinebook.entity.Screening;
import org.dewqryp.cinebook.entity.ScreeningSeat;
import org.dewqryp.cinebook.entity.ScreeningSeatStatus;
import org.dewqryp.cinebook.entity.Seat;
import org.dewqryp.cinebook.exception.ScreeningNotFoundException;
import org.dewqryp.cinebook.exception.ScreeningSeatAlreadyExistsException;
import org.dewqryp.cinebook.exception.ScreeningSeatHasBookingsException;
import org.dewqryp.cinebook.exception.ScreeningSeatHallMismatchException;
import org.dewqryp.cinebook.exception.ScreeningSeatNotFoundException;
import org.dewqryp.cinebook.exception.ScreeningSeatUnavailableException;
import org.dewqryp.cinebook.exception.SeatNotFoundException;
import org.dewqryp.cinebook.mapper.ScreeningSeatMapper;
import org.dewqryp.cinebook.repository.BookingSeatRepository;
import org.dewqryp.cinebook.repository.ScreeningRepository;
import org.dewqryp.cinebook.repository.ScreeningSeatRepository;
import org.dewqryp.cinebook.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScreeningSeatService {

    private final ScreeningSeatRepository screeningSeatRepository;
    private final ScreeningRepository screeningRepository;
    private final SeatRepository seatRepository;
    private final BookingSeatRepository bookingSeatRepository;

    @Transactional
    public ScreeningSeatResponse create(ScreeningSeatCreateRequest request) {
        Screening screening = screeningRepository.findById(request.screeningId())
                .orElseThrow(() -> new ScreeningNotFoundException("Screening not found"));
        Seat seat = seatRepository.findById(request.seatId())
                .orElseThrow(() -> new SeatNotFoundException("Seat not found"));

        if (!screening.getHall().getId().equals(seat.getHall().getId())) {
            throw new ScreeningSeatHallMismatchException("Seat must belong to the screening hall");
        }
        if (screeningSeatRepository.existsByScreeningIdAndSeatId(screening.getId(), seat.getId())) {
            throw new ScreeningSeatAlreadyExistsException("Seat is already registered for this screening");
        }

        ScreeningSeat screeningSeat = new ScreeningSeat(screening, seat, ScreeningSeatStatus.AVAILABLE);
        return ScreeningSeatMapper.toScreeningSeatResponse(screeningSeatRepository.save(screeningSeat));
    }

    public ScreeningSeatResponse findById(Long id) {
        return ScreeningSeatMapper.toScreeningSeatResponse(findScreeningSeat(id));
    }

    public List<ScreeningSeatResponse> findAllByScreeningId(Long screeningId) {
        if (screeningRepository.findById(screeningId).isEmpty()) {
            throw new ScreeningNotFoundException("Screening not found");
        }
        return screeningSeatRepository.findAllByScreeningId(screeningId).stream()
                .map(ScreeningSeatMapper::toScreeningSeatResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        ScreeningSeat screeningSeat = screeningSeatRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ScreeningSeatNotFoundException("Screening seat not found"));
        if (screeningSeat.getStatus() != ScreeningSeatStatus.AVAILABLE) {
            throw new ScreeningSeatUnavailableException("Only an available screening seat can be removed");
        }
        if (bookingSeatRepository.existsByScreeningSeatId(id)) {
            throw new ScreeningSeatHasBookingsException("Cannot remove a screening seat with booking history");
        }
        screeningSeatRepository.delete(screeningSeat);
    }

    private ScreeningSeat findScreeningSeat(Long id) {
        return screeningSeatRepository.findById(id)
                .orElseThrow(() -> new ScreeningSeatNotFoundException("Screening seat not found"));
    }
}
