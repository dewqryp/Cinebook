package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.hall.HallCreateRequest;
import org.dewqryp.cinebook.dto.request.hall.HallUpdateRequest;
import org.dewqryp.cinebook.dto.response.hall.HallResponse;
import org.dewqryp.cinebook.entity.Cinema;
import org.dewqryp.cinebook.entity.Hall;
import org.dewqryp.cinebook.exception.CinemaNotFoundException;
import org.dewqryp.cinebook.exception.HallCapacityTooSmallException;
import org.dewqryp.cinebook.exception.HallHasDependenciesException;
import org.dewqryp.cinebook.exception.HallNotFoundException;
import org.dewqryp.cinebook.exception.HallWithThisNameAlreadyExists;
import org.dewqryp.cinebook.mapper.HallMapper;
import org.dewqryp.cinebook.repository.CinemaRepository;
import org.dewqryp.cinebook.repository.HallRepository;
import org.dewqryp.cinebook.repository.ScreeningRepository;
import org.dewqryp.cinebook.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HallService {

    private final HallRepository hallRepository;
    private final CinemaRepository cinemaRepository;
    private final SeatRepository seatRepository;
    private final ScreeningRepository screeningRepository;

    @Transactional
    public HallResponse createHall(HallCreateRequest request) {
        Cinema cinema = findCinemaOrThrow(request.cinemaId());

        String normalizedName = request.name().trim();

        if (hallRepository.existsByCinemaIdAndNameIgnoreCase(
                cinema.getId(), normalizedName)) {
            throw new HallWithThisNameAlreadyExists(
                    "Hall with this name already exists"
            );
        }

        Hall hall = HallMapper.toHall(request, cinema);
        return HallMapper.toHallResponse(hallRepository.save(hall));
    }

    public HallResponse findHallById(Long hallId) {
        Hall hall = findHallOrThrow(hallId);
        return HallMapper.toHallResponse(hall);
    }

    public List<HallResponse> findAllHalls() {
        return hallRepository.findAll()
                .stream()
                .map(HallMapper::toHallResponse)
                .toList();
    }

    public List<HallResponse> findAllHallsByCinemaId(Long cinemaId) {
        findCinemaOrThrow(cinemaId);

        return hallRepository.findAllByCinemaId(cinemaId)
                .stream()
                .map(HallMapper::toHallResponse)
                .toList();
    }

    @Transactional
    public HallResponse updateHall(Long hallId, HallUpdateRequest request) {
        Hall hall = findHallOrThrow(hallId);
        Cinema newCinema = findCinemaOrThrow(request.cinemaId());

        String normalizedName = request.name().trim();

        if (hallRepository.existsByCinemaIdAndNameIgnoreCaseAndIdNot(
                newCinema.getId(), normalizedName, hallId)) {
            throw new HallWithThisNameAlreadyExists(
                    "Hall with this name already exists"
            );
        }

        boolean cinemaChanged =
                !hall.getCinema().getId().equals(newCinema.getId());

        if (cinemaChanged &&
                (seatRepository.existsByHallId(hallId)
                        || screeningRepository.existsByHallId(hallId))) {
            throw new HallHasDependenciesException(
                    "Cannot move hall with existing seats or screenings"
            );
        }

        long existingSeats = seatRepository.countByHallId(hallId);

        if (request.capacity() < existingSeats) {
            throw new HallCapacityTooSmallException(
                    "Hall capacity cannot be less than the existing number of seats"
            );
        }

        HallMapper.updateHall(hall, request, newCinema);

        return HallMapper.toHallResponse(hallRepository.save(hall));
    }

    @Transactional
    public void deleteHall(Long hallId) {
        Hall hall = findHallOrThrow(hallId);

        if (seatRepository.existsByHallId(hallId)
                || screeningRepository.existsByHallId(hallId)) {
            throw new HallHasDependenciesException(
                    "Cannot delete hall with existing seats or screenings"
            );
        }

        hallRepository.delete(hall);
    }

    private Hall findHallOrThrow(Long hallId) {
        return hallRepository.findById(hallId)
                .orElseThrow(() -> new HallNotFoundException("Hall not found"));
    }

    private Cinema findCinemaOrThrow(Long cinemaId) {
        return cinemaRepository.findById(cinemaId)
                .orElseThrow(() -> new CinemaNotFoundException("Cinema not found"));
    }
}