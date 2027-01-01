package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.screeningseat.ScreeningSeatCreateRequest;
import org.dewqryp.cinebook.dto.response.screeningseat.ScreeningSeatResponse;
import org.dewqryp.cinebook.entity.*;
import org.dewqryp.cinebook.exception.*;
import org.dewqryp.cinebook.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScreeningSeatServiceTest {

    @Mock
    private ScreeningSeatRepository screeningSeatRepository;
    @Mock
    private ScreeningRepository screeningRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private BookingSeatRepository bookingSeatRepository;
    @InjectMocks
    private ScreeningSeatService screeningSeatService;

    private Screening screening;
    private Seat seat;
    private ScreeningSeat screeningSeat;
    private ScreeningSeatCreateRequest request;

    @BeforeEach
    void setUp() {
        Movie movie = new Movie("A Movie", "Description", 120, AgeRating.PG_13);
        ReflectionTestUtils.setField(movie, "id", 1L);
        Cinema cinema = new Cinema("A Cinema", "Address");
        ReflectionTestUtils.setField(cinema, "id", 2L);
        Hall hall = new Hall("Hall A", 100, cinema);
        ReflectionTestUtils.setField(hall, "id", 3L);
        seat = new Seat(4, 5, hall);
        ReflectionTestUtils.setField(seat, "id", 6L);
        screening = new Screening(movie, hall,
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 12, 0),
                new java.math.BigDecimal("25.00"));
        ReflectionTestUtils.setField(screening, "id", 7L);
        screeningSeat = new ScreeningSeat(screening, seat, ScreeningSeatStatus.AVAILABLE);
        ReflectionTestUtils.setField(screeningSeat, "id", 8L);
        ReflectionTestUtils.setField(screeningSeat, "createdAt", LocalDateTime.of(2026, 12, 1, 9, 0));
        request = new ScreeningSeatCreateRequest(7L, 6L);
    }

    @Test
    void createsAvailableSeatForScreening() {
        when(screeningRepository.findById(7L)).thenReturn(Optional.of(screening));
        when(seatRepository.findById(6L)).thenReturn(Optional.of(seat));
        when(screeningSeatRepository.existsByScreeningIdAndSeatId(7L, 6L)).thenReturn(false);
        when(screeningSeatRepository.save(any(ScreeningSeat.class))).thenAnswer(invocation -> {
            ScreeningSeat saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 8L);
            ReflectionTestUtils.setField(saved, "createdAt", LocalDateTime.of(2026, 12, 1, 9, 0));
            return saved;
        });

        ScreeningSeatResponse response = screeningSeatService.create(request);

        assertEquals(8L, response.id());
        assertEquals(7L, response.screeningId());
        assertEquals(6L, response.seatId());
        assertEquals(4, response.rowNumber());
        assertEquals(5, response.seatNumber());
        assertEquals(ScreeningSeatStatus.AVAILABLE, response.status());
        verify(screeningSeatRepository).save(any(ScreeningSeat.class));
    }

    @Test
    void rejectsUnknownScreeningWithoutLoadingSeat() {
        when(screeningRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ScreeningNotFoundException.class, () -> screeningSeatService.create(request));

        verifyNoInteractions(seatRepository, screeningSeatRepository);
    }

    @Test
    void rejectsUnknownSeatWithoutCheckingDuplicate() {
        when(screeningRepository.findById(7L)).thenReturn(Optional.of(screening));
        when(seatRepository.findById(6L)).thenReturn(Optional.empty());

        assertThrows(SeatNotFoundException.class, () -> screeningSeatService.create(request));

        verify(screeningSeatRepository, never()).existsByScreeningIdAndSeatId(any(), any());
        verify(screeningSeatRepository, never()).save(any());
    }

    @Test
    void rejectsSeatFromDifferentHallWithoutCheckingDuplicate() {
        Cinema otherCinema = new Cinema("Other Cinema", "Address");
        ReflectionTestUtils.setField(otherCinema, "id", 22L);
        Hall otherHall = new Hall("Other Hall", 100, otherCinema);
        ReflectionTestUtils.setField(otherHall, "id", 33L);
        Seat foreignSeat = new Seat(1, 1, otherHall);
        ReflectionTestUtils.setField(foreignSeat, "id", 66L);
        when(screeningRepository.findById(7L)).thenReturn(Optional.of(screening));
        when(seatRepository.findById(66L)).thenReturn(Optional.of(foreignSeat));

        assertThrows(ScreeningSeatHallMismatchException.class,
                () -> screeningSeatService.create(new ScreeningSeatCreateRequest(7L, 66L)));

        verify(screeningSeatRepository, never()).existsByScreeningIdAndSeatId(any(), any());
        verify(screeningSeatRepository, never()).save(any());
    }

    @Test
    void rejectsDuplicatePairWithoutSaving() {
        when(screeningRepository.findById(7L)).thenReturn(Optional.of(screening));
        when(seatRepository.findById(6L)).thenReturn(Optional.of(seat));
        when(screeningSeatRepository.existsByScreeningIdAndSeatId(7L, 6L)).thenReturn(true);

        assertThrows(ScreeningSeatAlreadyExistsException.class,
                () -> screeningSeatService.create(request));

        verify(screeningSeatRepository, never()).save(any());
    }

    @Test
    void returnsScreeningSeatById() {
        when(screeningSeatRepository.findById(8L)).thenReturn(Optional.of(screeningSeat));

        ScreeningSeatResponse response = screeningSeatService.findById(8L);

        assertEquals(ScreeningSeatStatus.AVAILABLE, response.status());
        assertEquals(4, response.rowNumber());
        verify(screeningSeatRepository).findById(8L);
    }

    @Test
    void rejectsUnknownScreeningSeat() {
        when(screeningSeatRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ScreeningSeatNotFoundException.class,
                () -> screeningSeatService.findById(99L));
    }

    @Test
    void returnsEmptySeatListForExistingScreening() {
        when(screeningRepository.findById(7L)).thenReturn(Optional.of(screening));
        when(screeningSeatRepository.findAllByScreeningId(7L)).thenReturn(List.of());

        assertTrue(screeningSeatService.findAllByScreeningId(7L).isEmpty());

        verify(screeningRepository).findById(7L);
        verify(screeningSeatRepository).findAllByScreeningId(7L);
    }

    @Test
    void rejectsSeatListRequestForUnknownScreeningWithoutQueryingSeats() {
        when(screeningRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ScreeningNotFoundException.class,
                () -> screeningSeatService.findAllByScreeningId(99L));

        verify(screeningSeatRepository, never()).findAllByScreeningId(any());
    }

    @Test
    void rejectsDeleteWhenSeatIsHeldWithoutCheckingHistory() {
        ScreeningSeat heldSeat = new ScreeningSeat(screening, seat, ScreeningSeatStatus.HELD);
        when(screeningSeatRepository.findByIdForUpdate(8L)).thenReturn(Optional.of(heldSeat));

        assertThrows(ScreeningSeatUnavailableException.class, () -> screeningSeatService.delete(8L));

        verifyNoInteractions(bookingSeatRepository);
        verify(screeningSeatRepository, never()).delete(any(ScreeningSeat.class));
    }

    @Test
    void rejectsDeleteWhenScreeningSeatDoesNotExist() {
        when(screeningSeatRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThrows(ScreeningSeatNotFoundException.class, () -> screeningSeatService.delete(99L));

        verifyNoInteractions(bookingSeatRepository);
        verify(screeningSeatRepository, never()).delete(any(ScreeningSeat.class));
    }

    @Test
    void rejectsDeleteWhenSeatHasBookingHistory() {
        when(screeningSeatRepository.findByIdForUpdate(8L)).thenReturn(Optional.of(screeningSeat));
        when(bookingSeatRepository.existsByScreeningSeatId(8L)).thenReturn(true);

        assertThrows(ScreeningSeatHasBookingsException.class, () -> screeningSeatService.delete(8L));

        verify(screeningSeatRepository, never()).delete(any(ScreeningSeat.class));
    }

    @Test
    void deletesUnusedAvailableSeat() {
        when(screeningSeatRepository.findByIdForUpdate(8L)).thenReturn(Optional.of(screeningSeat));
        when(bookingSeatRepository.existsByScreeningSeatId(8L)).thenReturn(false);

        screeningSeatService.delete(8L);

        verify(screeningSeatRepository).delete(screeningSeat);
    }
}
