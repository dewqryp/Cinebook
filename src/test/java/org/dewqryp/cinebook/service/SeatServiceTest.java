package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.seat.SeatCreateRequest;
import org.dewqryp.cinebook.dto.request.seat.SeatUpdateRequest;
import org.dewqryp.cinebook.dto.response.seat.SeatResponse;
import org.dewqryp.cinebook.entity.Hall;
import org.dewqryp.cinebook.entity.Seat;
import org.dewqryp.cinebook.exception.HallNotFoundException;
import org.dewqryp.cinebook.exception.SeatHasDependenciesException;
import org.dewqryp.cinebook.exception.SeatNotFoundException;
import org.dewqryp.cinebook.exception.SeatWithThisPositionAlreadyExistsException;
import org.dewqryp.cinebook.repository.HallRepository;
import org.dewqryp.cinebook.repository.ScreeningSeatRepository;
import org.dewqryp.cinebook.repository.SeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SeatServiceTest {

    @Mock
    private SeatRepository seatRepository;
    @Mock
    private HallRepository hallRepository;
    @Mock
    private ScreeningSeatRepository screeningSeatRepository;
    @InjectMocks
    private SeatService seatService;

    private Hall hall;

    @BeforeEach
    void setUp() {
        hall = mock(Hall.class);
    }

    @Test
    void shouldCreateSeat() {
        SeatCreateRequest createRequest = new SeatCreateRequest(25, 20, 1L);
        when(hall.getId()).thenReturn(1L);
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(seatRepository.existsByHallIdAndRowNumberAndSeatNumber(hall.getId(), createRequest.rowNumber(), createRequest.seatNumber())).thenReturn(false);
        when(seatRepository.save(any(Seat.class))).thenAnswer(i -> i.getArgument(0));
        SeatResponse response =  seatService.createSeat(createRequest);
        assertAll(
                () -> assertEquals(createRequest.rowNumber(), response.rowNumber()),
                () -> assertEquals(createRequest.seatNumber(), response.seatNumber()),
                () -> assertEquals(createRequest.hallId(), response.hallId())

        );

        verify(hallRepository).findById(1L);
        verify(seatRepository).save(any(Seat.class));
        verify(seatRepository).existsByHallIdAndRowNumberAndSeatNumber(hall.getId(), createRequest.rowNumber(), createRequest.seatNumber());

    }

    @Test
    void shouldThrowExceptionWhenHallNotFoundOnCreate(){
        SeatCreateRequest createRequest = new SeatCreateRequest(25, 20, 1L);
        assertThrows(HallNotFoundException.class,  () -> seatService.createSeat(createRequest));
    }

    @Test
    void shouldThrowExceptionWhenSeatPositionAlreadyExistsOnCreate(){
        SeatCreateRequest createRequest = new SeatCreateRequest(25, 20, 1L);
        when(hall.getId()).thenReturn(1L);
        when(hallRepository.findById(1L)).thenReturn(Optional.of(hall));
        when(seatRepository.existsByHallIdAndRowNumberAndSeatNumber(hall.getId(), createRequest.rowNumber(), createRequest.seatNumber())).thenReturn(true);
        assertThrows(SeatWithThisPositionAlreadyExistsException.class,  () -> seatService.createSeat(createRequest));
        verify(seatRepository).existsByHallIdAndRowNumberAndSeatNumber(hall.getId(), createRequest.rowNumber(), createRequest.seatNumber());
        verify(hallRepository).findById(1L);
    }

    @Test
    void shouldFindSeatById(){
        when(hall.getId()).thenReturn(1L);
        when(seatRepository.findById(1L)).thenReturn(Optional.of(new Seat(25, 20, hall)));
        SeatResponse response = seatService.findSeatById(1L);
        assertAll(
                () -> assertEquals(25, response.rowNumber()),
                () -> assertEquals(20, response.seatNumber()),
                () -> assertEquals(1L, response.hallId())
        );
        verify(seatRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenSeatNotFoundOnFindById(){
        when(seatRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SeatNotFoundException.class, () -> seatService.findSeatById(1L));
        verify(seatRepository).findById(1L);
    }

    @Test
    void shouldFindAllSeats(){
        List<Seat> seats = new ArrayList<>();
        when(hall.getId()).thenReturn(1L);
        seats.add(new Seat(25, 20, hall));
        seats.add(new Seat(50, 40, hall));
        when(seatRepository.findAll()).thenReturn(seats);
        List<SeatResponse> response = seatService.findAllSeats();
        assertAll(
                () -> assertEquals(2, response.size()),
                () -> assertEquals(25, response.get(0).rowNumber()),
                () -> assertEquals(20, response.get(0).seatNumber()),
                () -> assertEquals(1L, response.get(0).hallId()),
                () -> assertEquals(50, response.get(1).rowNumber()),
                () -> assertEquals(40, response.get(1).seatNumber()),
                () -> assertEquals(1L, response.get(1).hallId())
        );
        verify(seatRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoSeatsExist(){
        when(seatRepository.findAll()).thenReturn(Collections.emptyList());
        List<SeatResponse> response = seatService.findAllSeats();
        assertTrue(response.isEmpty());
        verify(seatRepository).findAll();
    }

    @Test
    void shouldFindAllSeatsByHallId(){
        List<Seat> seats = new ArrayList<>();
        when(hall.getId()).thenReturn(1L);
        seats.add(new Seat(25, 20, hall));
        seats.add(new Seat(50, 40, hall));
        when(hallRepository.existsById(1L)).thenReturn(true);
        when(seatRepository.findAllByHallIdOrderByRowNumberAscSeatNumberAsc(1L)).thenReturn(seats);
        List<SeatResponse> response = seatService.findAllSeatsByHallId(1L);
        assertAll(
                () -> assertEquals(2, response.size()),
                () -> assertEquals(25, response.get(0).rowNumber()),
                () -> assertEquals(20, response.get(0).seatNumber()),
                () -> assertEquals(1L, response.get(0).hallId()),
                () -> assertEquals(50, response.get(1).rowNumber()),
                () -> assertEquals(40, response.get(1).seatNumber()),
                () -> assertEquals(1L, response.get(1).hallId())
        );
        verify(hallRepository).existsById(1L);
        verify(seatRepository).findAllByHallIdOrderByRowNumberAscSeatNumberAsc(1L);
    }

    @Test
    void shouldReturnEmptyListWhenHallHasNoSeats(){
        when(hallRepository.existsById(1L)).thenReturn(true);
        when(seatRepository.findAllByHallIdOrderByRowNumberAscSeatNumberAsc(1L)).thenReturn(Collections.emptyList());
        List<SeatResponse> response = seatService.findAllSeatsByHallId(1L);
        assertTrue(response.isEmpty());
        verify(hallRepository).existsById(1L);
        verify(seatRepository).findAllByHallIdOrderByRowNumberAscSeatNumberAsc(1L);
    }

    @Test
    void shouldThrowExceptionWhenHallNotFoundOnFindAllByHallId(){
        when(hallRepository.existsById(1L)).thenReturn(false);
        assertThrows(HallNotFoundException.class, () -> seatService.findAllSeatsByHallId(1L));
        verify(hallRepository).existsById(1L);
    }

    @Test
    void shouldUpdateSeat(){
        when(hall.getId()).thenReturn(1L);
        when(seatRepository.findById(1L)).thenReturn(Optional.of(new Seat(25, 20, hall)));
        SeatUpdateRequest updateRequest = new SeatUpdateRequest(50, 40);
        when(seatRepository.existsByHallIdAndRowNumberAndSeatNumberAndIdNot(hall.getId(), updateRequest.rowNumber(), updateRequest.seatNumber(), 1L)).thenReturn(false);
        when(screeningSeatRepository.existsBySeatId(1L)).thenReturn(false);
        when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));
        SeatResponse response = seatService.updateSeat(1L, updateRequest);
        assertAll(
                () -> assertEquals(50, response.rowNumber()),
                () -> assertEquals(40, response.seatNumber()),
                () -> assertEquals(1L, response.hallId())
        );
        verify(seatRepository).findById(1L);
        verify(seatRepository).existsByHallIdAndRowNumberAndSeatNumberAndIdNot(hall.getId(), updateRequest.rowNumber(), updateRequest.seatNumber(), 1L);
        verify(screeningSeatRepository).existsBySeatId(1L);
        verify(seatRepository).save(any(Seat.class));
    }

    @Test
    void shouldThrowExceptionWhenSeatNotFoundOnUpdate(){
        when(seatRepository.findById(1L)).thenReturn(Optional.empty());
        SeatUpdateRequest updateRequest = new SeatUpdateRequest(50, 40);
        assertThrows(SeatNotFoundException.class, () -> seatService.updateSeat(1L, updateRequest));
        verify(seatRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenSeatPositionAlreadyExistsOnUpdate(){
        when(hall.getId()).thenReturn(1L);
        when(seatRepository.findById(1L)).thenReturn(Optional.of(new Seat(25, 20, hall)));
        SeatUpdateRequest updateRequest = new SeatUpdateRequest(50, 40);
        when(seatRepository.existsByHallIdAndRowNumberAndSeatNumberAndIdNot(hall.getId(), updateRequest.rowNumber(), updateRequest.seatNumber(), 1L)).thenReturn(true);
        assertThrows(SeatWithThisPositionAlreadyExistsException.class, () -> seatService.updateSeat(1L, updateRequest));
        verify(seatRepository).findById(1L);
        verify(seatRepository).existsByHallIdAndRowNumberAndSeatNumberAndIdNot(hall.getId(), updateRequest.rowNumber(), updateRequest.seatNumber(), 1L);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingCoordinatesOfSeatWithScreeningDependencies(){
        when(hall.getId()).thenReturn(1L);
        when(seatRepository.findById(1L)).thenReturn(Optional.of(new Seat(25, 20, hall)));
        SeatUpdateRequest updateRequest = new SeatUpdateRequest(50, 40);
        when(seatRepository.existsByHallIdAndRowNumberAndSeatNumberAndIdNot(hall.getId(), updateRequest.rowNumber(), updateRequest.seatNumber(), 1L)).thenReturn(false);
        when(screeningSeatRepository.existsBySeatId(1L)).thenReturn(true);
        assertThrows(SeatHasDependenciesException.class, () -> seatService.updateSeat(1L, updateRequest));
        verify(seatRepository).findById(1L);
        verify(screeningSeatRepository).existsBySeatId(1L);
        verify(seatRepository).existsByHallIdAndRowNumberAndSeatNumberAndIdNot(hall.getId(), updateRequest.rowNumber(), updateRequest.seatNumber(), 1L);
        verify(screeningSeatRepository).existsBySeatId(1L);
    }

    @Test
    void shouldUpdateSeatWithoutChangingCoordinatesWhenItHasScreeningDependencies() {
        when(hall.getId()).thenReturn(1L);
        when(seatRepository.findById(1L))
                .thenReturn(Optional.of(new Seat(25, 20, hall)));

        SeatUpdateRequest updateRequest = new SeatUpdateRequest(25, 20);

        when(screeningSeatRepository.existsBySeatId(1L)).thenReturn(true);

        SeatResponse response = seatService.updateSeat(1L, updateRequest);

        assertAll(
                () -> assertEquals(25, response.rowNumber()),
                () -> assertEquals(20, response.seatNumber()),
                () -> assertEquals(1L, response.hallId())
        );

        verify(seatRepository).findById(1L);
        verify(screeningSeatRepository).existsBySeatId(1L);
        verify(seatRepository, never()).existsByHallIdAndRowNumberAndSeatNumberAndIdNot(
                any(), any(), any(), any()
        );
        verify(seatRepository).save(any(Seat.class));
    }

    @Test
    void shouldDeleteSeat() {
        when(seatRepository.findById(1L))
                .thenReturn(Optional.of(new Seat(25, 20, hall)));
        when(screeningSeatRepository.existsBySeatId(1L)).thenReturn(false);

        seatService.deleteSeat(1L);

        verify(seatRepository).findById(1L);
        verify(screeningSeatRepository).existsBySeatId(1L);
        verify(seatRepository).delete(any(Seat.class));
    }

    @Test
    void shouldThrowExceptionWhenSeatNotFoundOnDelete() {
        when(seatRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                SeatNotFoundException.class,
                () -> seatService.deleteSeat(1L)
        );

        verify(seatRepository).findById(1L);
        verify(screeningSeatRepository, never()).existsBySeatId(any());
        verify(seatRepository, never()).delete(any(Seat.class));
    }

    @Test
    void shouldThrowExceptionWhenDeletingSeatWithScreeningDependencies() {
        when(seatRepository.findById(1L))
                .thenReturn(Optional.of(new Seat(25, 20, hall)));
        when(screeningSeatRepository.existsBySeatId(1L)).thenReturn(true);

        assertThrows(
                SeatHasDependenciesException.class,
                () -> seatService.deleteSeat(1L)
        );

        verify(seatRepository).findById(1L);
        verify(screeningSeatRepository).existsBySeatId(1L);
        verify(seatRepository, never()).delete(any(Seat.class));
    }

}
