package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.cinema.CinemaCreateRequest;
import org.dewqryp.cinebook.dto.request.cinema.CinemaUpdateRequest;
import org.dewqryp.cinebook.dto.response.cinema.CinemaResponse;
import org.dewqryp.cinebook.entity.Cinema;
import org.dewqryp.cinebook.exception.CinemaNotFoundException;
import org.dewqryp.cinebook.exception.CinemaWithThisNameAlreadyExistsException;
import org.dewqryp.cinebook.repository.CinemaRepository;
import org.dewqryp.cinebook.repository.HallRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CinemaServiceTest {
    @Mock
    private CinemaRepository cinemaRepository;
    @Mock
    private HallRepository hallRepository;
    @InjectMocks
    private CinemaService cinemaService;
    @Test
    void updateRejectsDuplicateNameAfterTrimming() {
        Cinema cinema = new Cinema("Another Cinema", "Address");
        Long cinemaId = 1L;

        when(cinemaRepository.findById(cinemaId)).thenReturn(Optional.of(cinema));
        when(cinemaRepository.existsByNameIgnoreCaseAndIdNot("Grand Cinema", cinemaId)).thenReturn(true);

        assertThrows(CinemaWithThisNameAlreadyExistsException.class,
                () -> cinemaService.updateCinema(
                        new CinemaUpdateRequest("  Grand Cinema  ", "Address"), cinemaId));
        verify(cinemaRepository, never()).save(any(Cinema.class));
        verify(cinemaRepository).existsByNameIgnoreCaseAndIdNot("Grand Cinema", cinemaId);
    }

    @Test
    void shouldCreateCinemaSuccessfully() {
        when(cinemaRepository.existsByNameIgnoreCase("Cinema")).thenReturn(false);
        when(cinemaRepository.save(any(Cinema.class))).thenAnswer(invocation -> invocation.getArgument(0));
        CinemaResponse result = cinemaService.createCinema(new CinemaCreateRequest("Cinema", "Address"));
        assertEquals("Cinema", result.name());
        assertEquals("Address", result.address());
        verify(cinemaRepository).existsByNameIgnoreCase("Cinema");
        verify(cinemaRepository).save(any(Cinema.class));

    }

    @Test
    void shouldRejectCreationWhenCinemaNameAlreadyExists(){
        when(cinemaRepository.existsByNameIgnoreCase("Cinema")).thenReturn(true);
        assertThrows(CinemaWithThisNameAlreadyExistsException.class, () -> cinemaService.createCinema(new CinemaCreateRequest("Cinema", "Address")));
        verify(cinemaRepository).existsByNameIgnoreCase("Cinema");
        verify(cinemaRepository, never()).save(any(Cinema.class));
    }

    @Test
    void shouldRejectCreationWhenCinemaNameAlreadyExistsAfterTrimming(){
        CinemaCreateRequest cinemaCreateRequest = new CinemaCreateRequest("     Cinema      ", "Address");
        when(cinemaRepository.existsByNameIgnoreCase("Cinema")).thenReturn(true);
        assertThrows(CinemaWithThisNameAlreadyExistsException.class, () -> cinemaService.createCinema(cinemaCreateRequest));
        verify(cinemaRepository).existsByNameIgnoreCase("Cinema");
        verify(cinemaRepository, never()).save(any(Cinema.class));
    }

    @Test
    void shouldFindCinemaByIdSuccessfully(){
        Cinema cinema = new Cinema("Cinema", "Address");
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        CinemaResponse result = cinemaService.findCinemaById(1L);
        assertEquals("Cinema", result.name());
        assertEquals("Address", result.address());
        verify(cinemaRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenCinemaNotFound(){
        when(cinemaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CinemaNotFoundException.class, () -> cinemaService.findCinemaById(1L));
        verify(cinemaRepository).findById(1L);
    }

    @Test
    void shouldUpdateCinemaSuccessfully(){
        Cinema cinema = new Cinema("Cinema", "Address");
        CinemaUpdateRequest cinemaUpdateRequest = new CinemaUpdateRequest("Updated Cinema", "Updated Address");
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(cinemaRepository.existsByNameIgnoreCaseAndIdNot("Updated Cinema", 1L)).thenReturn(false);
        when(cinemaRepository.save(cinema)).thenAnswer(invocation -> invocation.getArgument(0));
        CinemaResponse result = cinemaService.updateCinema(cinemaUpdateRequest, 1L);
        assertEquals("Updated Cinema", result.name());
        assertEquals("Updated Address", result.address());
        verify(cinemaRepository).findById(1L);
        verify(cinemaRepository).save(cinema);
    }

    @Test
    void shouldRejectUpdateWhenCinemaNameAlreadyExists(){
        Cinema cinema = new Cinema("Cinema", "Address");
        CinemaUpdateRequest cinemaUpdateRequest = new CinemaUpdateRequest("Updated Cinema", "Updated Address");
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(cinemaRepository.existsByNameIgnoreCaseAndIdNot("Updated Cinema", 1L)).thenReturn(true);
        assertThrows(CinemaWithThisNameAlreadyExistsException.class, () -> cinemaService.updateCinema(cinemaUpdateRequest, 1L));
        verify(cinemaRepository).findById(1L);
        verify(cinemaRepository).existsByNameIgnoreCaseAndIdNot("Updated Cinema", 1L);
        verify(cinemaRepository, never()).save(cinema);
    }
}

