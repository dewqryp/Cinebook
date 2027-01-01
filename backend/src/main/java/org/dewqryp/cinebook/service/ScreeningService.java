package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.screening.ScreeningRequest;
import org.dewqryp.cinebook.dto.response.screening.ScreeningResponse;
import org.dewqryp.cinebook.entity.Hall;
import org.dewqryp.cinebook.entity.Movie;
import org.dewqryp.cinebook.entity.Screening;
import org.dewqryp.cinebook.exception.HallNotFoundException;
import org.dewqryp.cinebook.exception.InvalidScreeningTimeException;
import org.dewqryp.cinebook.exception.MovieNotFoundException;
import org.dewqryp.cinebook.exception.ScreeningHasDependenciesException;
import org.dewqryp.cinebook.exception.ScreeningNotFoundException;
import org.dewqryp.cinebook.exception.ScreeningTimeConflictException;
import org.dewqryp.cinebook.mapper.ScreeningMapper;
import org.dewqryp.cinebook.repository.BookingRepository;
import org.dewqryp.cinebook.repository.HallRepository;
import org.dewqryp.cinebook.repository.MovieRepository;
import org.dewqryp.cinebook.repository.ScreeningRepository;
import org.dewqryp.cinebook.repository.ScreeningSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScreeningService {

    private final ScreeningRepository screeningRepository;
    private final MovieRepository movieRepository;
    private final HallRepository hallRepository;
    private final ScreeningSeatRepository screeningSeatRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    public ScreeningResponse create(ScreeningRequest request) {
        validateTimeRange(request);
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new MovieNotFoundException("Movie not found"));
        Hall hall = findHallForUpdate(request.hallId());
        ensureNoOverlap(hall.getId(), request, null);

        Screening screening = ScreeningMapper.toScreening(request, movie, hall);
        return ScreeningMapper.toScreeningResponse(screeningRepository.save(screening));
    }

    public ScreeningResponse findById(Long id) {
        return ScreeningMapper.toScreeningResponse(findScreening(id));
    }

    public List<ScreeningResponse> findAll() {
        return screeningRepository.findAll().stream()
                .map(ScreeningMapper::toScreeningResponse)
                .toList();
    }

    public List<ScreeningResponse> findAllByHallId(Long hallId) {
        if (!hallRepository.existsById(hallId)) {
            throw new HallNotFoundException("Hall not found");
        }
        return screeningRepository.findAllByHallId(hallId).stream()
                .map(ScreeningMapper::toScreeningResponse)
                .toList();
    }

    @Transactional
    public ScreeningResponse update(Long id, ScreeningRequest request) {
        validateTimeRange(request);
        Screening screening = findScreening(id);
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new MovieNotFoundException("Movie not found"));
        Hall hall = findHallForUpdate(request.hallId());
        ensureNoOverlap(hall.getId(), request, id);

        ScreeningMapper.updateScreening(screening, request, movie, hall);
        return ScreeningMapper.toScreeningResponse(screeningRepository.save(screening));
    }

    @Transactional
    public void delete(Long id) {
        Screening screening = findScreening(id);
        findHallForUpdate(screening.getHall().getId());
        if (screeningSeatRepository.existsByScreeningId(id) || bookingRepository.existsByScreeningId(id)) {
            throw new ScreeningHasDependenciesException("Cannot delete a screening with seats or bookings");
        }
        screeningRepository.delete(screening);
    }

    private Screening findScreening(Long id) {
        return screeningRepository.findById(id)
                .orElseThrow(() -> new ScreeningNotFoundException("Screening not found"));
    }

    private Hall findHallForUpdate(Long hallId) {
        return hallRepository.findByIdForUpdate(hallId)
                .orElseThrow(() -> new HallNotFoundException("Hall not found"));
    }

    private void validateTimeRange(ScreeningRequest request) {
        if (request.startTime() == null || request.endTime() == null
                || !request.endTime().isAfter(request.startTime())) {
            throw new InvalidScreeningTimeException("endTime must be after startTime");
        }
    }

    private void ensureNoOverlap(Long hallId, ScreeningRequest request, Long excludedScreeningId) {
        boolean overlaps = excludedScreeningId == null
                ? screeningRepository.existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThan(
                        hallId, request.endTime(), request.startTime())
                : screeningRepository.existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(
                        hallId, request.endTime(), request.startTime(), excludedScreeningId);

        if (overlaps) {
            throw new ScreeningTimeConflictException("Screening overlaps another screening in this hall");
        }
    }
}
