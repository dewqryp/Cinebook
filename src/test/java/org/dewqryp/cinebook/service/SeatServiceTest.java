package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.seat.SeatCreateRequest;
import org.dewqryp.cinebook.dto.response.seat.SeatResponse;
import org.dewqryp.cinebook.entity.Cinema;
import org.dewqryp.cinebook.entity.Hall;
import org.dewqryp.cinebook.entity.Seat;
import org.dewqryp.cinebook.repository.HallRepository;
import org.dewqryp.cinebook.repository.ScreeningRepository;
import org.dewqryp.cinebook.repository.ScreeningSeatRepository;
import org.dewqryp.cinebook.repository.SeatRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

    @Test
    void shouldCreateSeat() {
        Hall hall = mock(Hall.class);
        when(hall.getId()).thenReturn(1L);
        SeatCreateRequest createRequest = new SeatCreateRequest(25, 20, 1L);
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



}
