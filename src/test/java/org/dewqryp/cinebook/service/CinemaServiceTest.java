package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.cinema.CinemaCreateRequest;
import org.dewqryp.cinebook.dto.request.cinema.CinemaUpdateRequest;
import org.dewqryp.cinebook.dto.response.cinema.CinemaResponse;
import org.dewqryp.cinebook.entity.Cinema;
import org.dewqryp.cinebook.exception.CinemaHasHallsException;
import org.dewqryp.cinebook.exception.CinemaNotFoundException;
import org.dewqryp.cinebook.exception.CinemaWithThisNameAlreadyExistsException;
import org.dewqryp.cinebook.repository.CinemaRepository;
import org.dewqryp.cinebook.repository.HallRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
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

    @Test
    void shouldDeleteCinemaSuccessfully(){
        Cinema cinema = new Cinema("Cinema", "Address");
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(hallRepository.existsByCinemaId(1L)).thenReturn(false);
        cinemaService.deleteCinema(1L);
        verify(cinemaRepository).findById(1L);
        verify(hallRepository).existsByCinemaId(1L);
        verify(cinemaRepository).delete(cinema);
    }

    @Test
    void shouldRejectDeletionWhenCinemaHasHalls(){
        Cinema cinema = new Cinema("Cinema", "Address");
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(hallRepository.existsByCinemaId(1L)).thenReturn(true);
        assertThrows(CinemaHasHallsException.class, () -> cinemaService.deleteCinema(1L));
        verify(cinemaRepository).findById(1L);
        verify(hallRepository).existsByCinemaId(1L);
        verify(cinemaRepository, never()).delete(cinema);
    }

    @Test
    void shouldFindAllCinemasSuccessfully(){
        Cinema cinema1 = new Cinema("Cinema", "Address");
        Cinema cinema2 = new Cinema("Cinema2", "Address2");
        when(cinemaRepository.findAll()).thenReturn(List.of(cinema1, cinema2));
        List<CinemaResponse> result = cinemaService.findAllCinemas();
        assertEquals(2, result.size());
        assertEquals("Cinema", result.get(0).name());
        assertEquals("Address", result.get(0).address());
        assertEquals("Cinema2", result.get(1).name());
        assertEquals("Address2", result.get(1).address());
        verify(cinemaRepository).findAll();
    }

    @Test
    void shouldThrowExceptionWhenCinemaNotFoundDuringUpdate(){
        when(cinemaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CinemaNotFoundException.class, () -> cinemaService.updateCinema(new CinemaUpdateRequest("Updated Cinema", "Updated Address"), 1L));
        verify(cinemaRepository).findById(1L);
        verify(cinemaRepository, never()).save(any(Cinema.class));
    }

    @Test
    void shouldThrowExceptionWhenCinemaNotFoundDuringDeletion(){
        when(cinemaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CinemaNotFoundException.class, () -> cinemaService.deleteCinema(1L));
        verify(cinemaRepository).findById(1L);
        verify(cinemaRepository, never()).delete(any(Cinema.class));
    }

    @Test
    void shouldAllowUpdateWithoutChangingCinemaName(){
        Cinema cinema = new Cinema("Cinema", "Address");
        CinemaUpdateRequest cinemaUpdateRequest = new CinemaUpdateRequest("Cinema", "Updated Address");
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(cinemaRepository.existsByNameIgnoreCaseAndIdNot("Cinema", 1L)).thenReturn(false);
        when(cinemaRepository.save(cinema)).thenAnswer(invocation -> invocation.getArgument(0));
        CinemaResponse result = cinemaService.updateCinema(cinemaUpdateRequest, 1L);
        assertEquals("Cinema", result.name());
        assertEquals("Updated Address", result.address());
        verify(cinemaRepository).findById(1L);
        verify(cinemaRepository).save(cinema);

    }

    @Test
    void shouldReturnEmptyListWhenNoCinemasExist(){
        when(cinemaRepository.findAll()).thenReturn(Collections.emptyList());
        List<CinemaResponse> result = cinemaService.findAllCinemas();
        assertTrue(result.isEmpty());
        verify(cinemaRepository).findAll();
    }
}

