
package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.hall.HallCreateRequest;
import org.dewqryp.cinebook.dto.request.hall.HallUpdateRequest;
import org.dewqryp.cinebook.dto.response.hall.HallResponse;
import org.dewqryp.cinebook.entity.Cinema;
import org.dewqryp.cinebook.entity.Hall;
import org.dewqryp.cinebook.exception.*;
import org.dewqryp.cinebook.repository.CinemaRepository;
import org.dewqryp.cinebook.repository.HallRepository;
import org.dewqryp.cinebook.repository.ScreeningRepository;
import org.dewqryp.cinebook.repository.SeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HallServiceTest {

    @Mock
    private CinemaRepository cinemaRepository;

    @Mock
    private HallRepository hallRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private ScreeningRepository screeningRepository;

    @InjectMocks
    private HallService hallService;

    private Cinema cinema;
    private Cinema anotherCinema;
    private Hall hall;

    @BeforeEach
    void setUp() {
        cinema = mock(Cinema.class);
        anotherCinema = mock(Cinema.class);
        hall = new Hall("Hall 1", 100, cinema);
    }


    @Test
    void createHall_shouldCreateHall() {
        when(cinema.getId()).thenReturn(1L);
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(hallRepository.existsByCinemaIdAndNameIgnoreCase(1L, "Hall 1")).thenReturn(false);
        when(hallRepository.save(any(Hall.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HallCreateRequest request = new HallCreateRequest("Hall 1", 100, 1L);

        HallResponse response = hallService.createHall(request);

        assertAll(
                () -> assertEquals("Hall 1", response.name()),
                () -> assertEquals(100, response.capacity()),
                () -> assertEquals(1L, response.cinemaId())
        );

        verify(hallRepository).save(any(Hall.class));
    }

    @Test
    void createHall_shouldThrowExceptionWhenCinemaDoesNotExist() {
        when(cinemaRepository.findById(1L)).thenReturn(Optional.empty());

        HallCreateRequest request = new HallCreateRequest("Hall 1", 100, 1L);

        assertThrows(CinemaNotFoundException.class, () -> hallService.createHall(request));

        verify(hallRepository, never()).save(any(Hall.class));
    }

    @Test
    void createHall_shouldThrowExceptionWhenHallNameAlreadyExists() {
        when(cinema.getId()).thenReturn(1L);
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(hallRepository.existsByCinemaIdAndNameIgnoreCase(1L, "Hall 1")).thenReturn(true);

        HallCreateRequest request = new HallCreateRequest("Hall 1", 100, 1L);

        assertThrows(HallWithThisNameAlreadyExists.class, () -> hallService.createHall(request));

        verify(hallRepository, never()).save(any(Hall.class));
    }


    @Test
    void findHallById_shouldReturnHall() {
        when(cinema.getId()).thenReturn(1L);
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));

        HallResponse response = hallService.findHallById(1L);

        assertAll(
                () -> assertEquals("Hall 1", response.name()),
                () -> assertEquals(100, response.capacity()),
                () -> assertEquals(1L, response.cinemaId())
        );
    }

    @Test
    void findHallById_shouldThrowExceptionWhenHallDoesNotExist() {
        when(hallRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(HallNotFoundException.class, () -> hallService.findHallById(1L));
    }

    @Test
    void findAllHalls_shouldReturnAllHalls() {
        when(cinema.getId()).thenReturn(1L);

        Hall secondHall = new Hall("Hall 2", 150, cinema);
        when(hallRepository.findAll()).thenReturn(List.of(hall, secondHall));

        List<HallResponse> response = hallService.findAllHalls();

        assertEquals(2, response.size());
        assertEquals("Hall 1", response.get(0).name());
        assertEquals("Hall 2", response.get(1).name());
    }

    @Test
    void findAllHalls_shouldReturnEmptyListWhenNoHallsExist() {
        when(hallRepository.findAll()).thenReturn(List.of());

        List<HallResponse> response = hallService.findAllHalls();

        assertTrue(response.isEmpty());
    }


    @Test
    void findAllHallsByCinemaId_shouldReturnHalls() {
        when(cinema.getId()).thenReturn(1L);
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(hallRepository.findAllByCinemaId(1L)).thenReturn(List.of(hall));

        List<HallResponse> response = hallService.findAllHallsByCinemaId(1L);

        assertEquals(1, response.size());
        assertEquals("Hall 1", response.getFirst().name());
    }

    @Test
    void findAllHallsByCinemaId_shouldReturnEmptyListWhenNoHallsExist() {
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(hallRepository.findAllByCinemaId(1L)).thenReturn(List.of());

        List<HallResponse> response = hallService.findAllHallsByCinemaId(1L);

        assertTrue(response.isEmpty());
    }

    @Test
    void findAllHallsByCinemaId_shouldThrowExceptionWhenCinemaDoesNotExist() {
        when(cinemaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CinemaNotFoundException.class, () -> hallService.findAllHallsByCinemaId(1L));

        verify(hallRepository, never()).findAllByCinemaId(anyLong());
    }


    @Test
    void updateHall_shouldUpdateHall() {
        when(cinema.getId()).thenReturn(1L);
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(hallRepository.existsByCinemaIdAndNameIgnoreCaseAndIdNot(1L, "Updated Hall", 1L)).thenReturn(false);
        when(seatRepository.countByHallId(1L)).thenReturn(50L);
        when(hallRepository.save(any(Hall.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HallUpdateRequest request = new HallUpdateRequest("Updated Hall", 150, 1L);

        HallResponse response = hallService.updateHall(1L, request);

        assertAll(
                () -> assertEquals("Updated Hall", response.name()),
                () -> assertEquals(150, response.capacity()),
                () -> assertEquals(1L, response.cinemaId())
        );
    }

    @Test
    void updateHall_shouldThrowExceptionWhenHallDoesNotExist() {
        when(hallRepository.findById(1L)).thenReturn(Optional.empty());

        HallUpdateRequest request = new HallUpdateRequest("Updated Hall", 150, 1L);

        assertThrows(HallNotFoundException.class, () -> hallService.updateHall(1L, request));
    }

    @Test
    void updateHall_shouldThrowExceptionWhenCinemaDoesNotExist() {
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(cinemaRepository.findById(2L)).thenReturn(Optional.empty());

        HallUpdateRequest request = new HallUpdateRequest("Updated Hall", 150, 2L);

        assertThrows(CinemaNotFoundException.class, () -> hallService.updateHall(1L, request));
    }

    @Test
    void updateHall_shouldThrowExceptionWhenHallNameAlreadyExists() {
        when(cinema.getId()).thenReturn(1L);
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(hallRepository.existsByCinemaIdAndNameIgnoreCaseAndIdNot(1L, "Hall 2", 1L)).thenReturn(true);

        HallUpdateRequest request = new HallUpdateRequest("Hall 2", 150, 1L);

        assertThrows(HallWithThisNameAlreadyExists.class, () -> hallService.updateHall(1L, request));
    }

    @Test
    void updateHall_shouldThrowExceptionWhenCapacityIsLessThanExistingSeats() {
        when(cinema.getId()).thenReturn(1L);
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(cinemaRepository.findById(1L)).thenReturn(Optional.of(cinema));
        when(hallRepository.existsByCinemaIdAndNameIgnoreCaseAndIdNot(1L, "Hall 1", 1L)).thenReturn(false);
        when(seatRepository.countByHallId(1L)).thenReturn(50L);

        HallUpdateRequest request = new HallUpdateRequest("Hall 1", 40, 1L);

        assertThrows(HallCapacityTooSmallException.class, () -> hallService.updateHall(1L, request));
    }

    @Test
    void updateHall_shouldThrowExceptionWhenMovingHallWithSeats() {
        when(cinema.getId()).thenReturn(1L);
        when(anotherCinema.getId()).thenReturn(2L);
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(cinemaRepository.findById(2L)).thenReturn(Optional.of(anotherCinema));
        when(hallRepository.existsByCinemaIdAndNameIgnoreCaseAndIdNot(2L, "Hall 1", 1L)).thenReturn(false);
        when(seatRepository.existsByHallId(1L)).thenReturn(true);

        HallUpdateRequest request = new HallUpdateRequest("Hall 1", 150, 2L);

        assertThrows(HallHasDependenciesException.class, () -> hallService.updateHall(1L, request));
    }

    @Test
    void updateHall_shouldThrowExceptionWhenMovingHallWithScreenings() {
        when(cinema.getId()).thenReturn(1L);
        when(anotherCinema.getId()).thenReturn(2L);
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(cinemaRepository.findById(2L)).thenReturn(Optional.of(anotherCinema));
        when(hallRepository.existsByCinemaIdAndNameIgnoreCaseAndIdNot(2L, "Hall 1", 1L)).thenReturn(false);
        when(seatRepository.existsByHallId(1L)).thenReturn(false);
        when(screeningRepository.existsByHallId(1L)).thenReturn(true);

        HallUpdateRequest request = new HallUpdateRequest("Hall 1", 150, 2L);

        assertThrows(HallHasDependenciesException.class, () -> hallService.updateHall(1L, request));
    }

    @Test
    void updateHall_shouldMoveHallWhenItHasNoDependencies() {
        when(cinema.getId()).thenReturn(1L);
        when(anotherCinema.getId()).thenReturn(2L);
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(cinemaRepository.findById(2L)).thenReturn(Optional.of(anotherCinema));
        when(hallRepository.existsByCinemaIdAndNameIgnoreCaseAndIdNot(2L, "Hall 1", 1L)).thenReturn(false);
        when(seatRepository.existsByHallId(1L)).thenReturn(false);
        when(screeningRepository.existsByHallId(1L)).thenReturn(false);
        when(seatRepository.countByHallId(1L)).thenReturn(0L);
        when(hallRepository.save(any(Hall.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HallUpdateRequest request = new HallUpdateRequest("Hall 1", 150, 2L);

        HallResponse response = hallService.updateHall(1L, request);

        assertEquals(2L, response.cinemaId());
    }



    @Test
    void deleteHall_shouldDeleteHall() {
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(seatRepository.existsByHallId(1L)).thenReturn(false);
        when(screeningRepository.existsByHallId(1L)).thenReturn(false);

        hallService.deleteHall(1L);

        verify(hallRepository).delete(hall);
    }

    @Test
    void deleteHall_shouldThrowExceptionWhenHallDoesNotExist() {
        when(hallRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(HallNotFoundException.class, () -> hallService.deleteHall(1L));

        verify(hallRepository, never()).delete(any(Hall.class));
    }

    @Test
    void deleteHall_shouldThrowExceptionWhenHallHasSeats() {
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(seatRepository.existsByHallId(1L)).thenReturn(true);

        assertThrows(HallHasDependenciesException.class, () -> hallService.deleteHall(1L));

        verify(hallRepository, never()).delete(any(Hall.class));
    }

    @Test
    void deleteHall_shouldThrowExceptionWhenHallHasScreenings() {
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(seatRepository.existsByHallId(1L)).thenReturn(false);
        when(screeningRepository.existsByHallId(1L)).thenReturn(true);

        assertThrows(HallHasDependenciesException.class, () -> hallService.deleteHall(1L));

        verify(hallRepository, never()).delete(any(Hall.class));
    }
}
