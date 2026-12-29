package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.cinema.CinemaCreateRequest;
import org.dewqryp.cinebook.dto.request.cinema.CinemaUpdateRequest;
import org.dewqryp.cinebook.dto.response.cinema.CinemaResponse;
import org.dewqryp.cinebook.entity.Cinema;
import org.dewqryp.cinebook.exception.CinemaHasHallsException;
import org.dewqryp.cinebook.exception.CinemaNotFoundException;
import org.dewqryp.cinebook.exception.CinemaWithThisNameAlreadyExistsException;
import org.dewqryp.cinebook.mapper.CinemaMapper;
import org.dewqryp.cinebook.repository.CinemaRepository;
import org.dewqryp.cinebook.repository.HallRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CinemaService{

    private final CinemaRepository cinemaRepository;
    private final HallRepository hallRepository;

    @Transactional
    public CinemaResponse createCinema(CinemaCreateRequest cinemaCreateRequest){
        if(cinemaRepository.existsByNameIgnoreCase(cinemaCreateRequest.name().trim())){
            throw new CinemaWithThisNameAlreadyExistsException("Cinema with this name already exists");
        }
        return CinemaMapper.toCinemaResponse(cinemaRepository.save(CinemaMapper.toCinema(cinemaCreateRequest)));
    }

    public CinemaResponse findCinemaById(Long cinemaId){
        return CinemaMapper.toCinemaResponse(cinemaRepository.findById(cinemaId).orElseThrow(() -> new CinemaNotFoundException("Cinema not found")));
    }

    public List<CinemaResponse> findAllCinemas(){
        return cinemaRepository.findAll().stream().map(CinemaMapper::toCinemaResponse).toList();
    }

    @Transactional
    public CinemaResponse updateCinema(CinemaUpdateRequest cinemaUpdateRequest, Long cinemaId){
        Cinema cinema = cinemaRepository.findById(cinemaId).orElseThrow(() -> new CinemaNotFoundException("Cinema not found"));

        if(cinemaRepository.existsByNameIgnoreCaseAndIdNot(cinemaUpdateRequest.name().trim(), cinemaId)){
            throw new CinemaWithThisNameAlreadyExistsException("Cinema name already in use");
        }
        CinemaMapper.updateCinema(cinema, cinemaUpdateRequest);
        return CinemaMapper.toCinemaResponse(cinemaRepository.save(cinema));
    }

    @Transactional
    public void deleteCinema(Long cinemaId){
        Cinema cinema = cinemaRepository.findById(cinemaId).orElseThrow(() -> new CinemaNotFoundException("Cinema not found"));
        if(hallRepository.existsByCinemaId(cinemaId)){
            throw new CinemaHasHallsException("Cannot delete cinema with existing halls");
        }
        cinemaRepository.delete(cinema);
    }

}
