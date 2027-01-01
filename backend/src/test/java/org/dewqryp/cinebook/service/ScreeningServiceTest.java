package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.screening.ScreeningRequest;
import org.dewqryp.cinebook.dto.response.screening.ScreeningResponse;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScreeningServiceTest {

    @Mock
    private ScreeningRepository screeningRepository;
    @Mock
    private MovieRepository movieRepository;
    @Mock
    private HallRepository hallRepository;
    @Mock
    private ScreeningSeatRepository screeningSeatRepository;
    @Mock
    private BookingRepository bookingRepository;
    @InjectMocks
    private ScreeningService screeningService;

    private Movie movie;
    private Hall hall;
    private Screening screening;
    private ScreeningRequest request;

    @BeforeEach
    void setUp() {
        movie = new Movie("A Movie", "Description", 120, AgeRating.PG_13);
        ReflectionTestUtils.setField(movie, "id", 10L);
        Cinema cinema = new Cinema("A Cinema", "Address");
        ReflectionTestUtils.setField(cinema, "id", 20L);
        hall = new Hall("Hall A", 100, cinema);
        ReflectionTestUtils.setField(hall, "id", 30L);
        request = request(10L, 30L, 10, 12);
        screening = new Screening(movie, hall, request.startTime(), request.endTime(), request.price());
        ReflectionTestUtils.setField(screening, "id", 40L);
        ReflectionTestUtils.setField(screening, "createdAt", request.startTime().minusDays(1));
    }

    @Test
    void createsScreeningAfterCheckingReferencesAndOverlap() {
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(hallRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(hall));
        when(screeningRepository.existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThan(
                30L, request.endTime(), request.startTime())).thenReturn(false);
        when(screeningRepository.save(any(Screening.class))).thenAnswer(invocation -> {
            Screening saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 40L);
            ReflectionTestUtils.setField(saved, "createdAt", request.startTime());
            return saved;
        });

        ScreeningResponse response = screeningService.create(request);

        assertEquals(40L, response.id());
        assertEquals("A Movie", response.movieTitle());
        assertEquals("Hall A", response.hallName());
        assertEquals(new BigDecimal("25.00"), response.price());
        verify(hallRepository).findByIdForUpdate(30L);
        verify(screeningRepository).save(any(Screening.class));
    }

    @Test
    void rejectsUnknownMovieWithoutLockingHallOrSaving() {
        when(movieRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> screeningService.create(request));

        verifyNoInteractions(hallRepository, screeningRepository);
    }

    @Test
    void rejectsUnknownHallWithoutCheckingOverlapOrSaving() {
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(hallRepository.findByIdForUpdate(30L)).thenReturn(Optional.empty());

        assertThrows(HallNotFoundException.class, () -> screeningService.create(request));

        verify(screeningRepository, never()).existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThan(
                any(), any(), any());
        verify(screeningRepository, never()).save(any());
    }

    @Test
    void rejectsEndTimeEqualToStartTimeBeforeRepositoryCalls() {
        ScreeningRequest invalid = new ScreeningRequest(
                10L, 30L, request.startTime(), request.startTime(), request.price());

        assertThrows(InvalidScreeningTimeException.class, () -> screeningService.create(invalid));

        verifyNoInteractions(movieRepository, hallRepository, screeningRepository);
    }

    @Test
    void rejectsOverlappingScreeningWithoutSaving() {
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(hallRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(hall));
        when(screeningRepository.existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThan(
                30L, request.endTime(), request.startTime())).thenReturn(true);

        assertThrows(ScreeningTimeConflictException.class, () -> screeningService.create(request));

        verify(screeningRepository, never()).save(any());
    }

    @Test
    void allowsTouchingIntervalsWhenRepositoryReportsNoStrictOverlap() {
        ScreeningRequest touching = request(10L, 30L, 12, 14);
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(hallRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(hall));
        when(screeningRepository.existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThan(
                30L, touching.endTime(), touching.startTime())).thenReturn(false);
        when(screeningRepository.save(any(Screening.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> screeningService.create(touching));

        verify(screeningRepository).existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThan(
                30L, touching.endTime(), touching.startTime());
        verify(screeningRepository).save(any(Screening.class));
    }

    @Test
    void updatesScreeningExcludingItsOwnIdFromConflictCheck() {
        when(screeningRepository.findById(40L)).thenReturn(Optional.of(screening));
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(hallRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(hall));
        when(screeningRepository.existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(
                30L, request.endTime(), request.startTime(), 40L)).thenReturn(false);
        when(screeningRepository.save(screening)).thenReturn(screening);

        ScreeningResponse response = screeningService.update(40L, request);

        assertEquals(40L, response.id());
        verify(screeningRepository).existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(
                30L, request.endTime(), request.startTime(), 40L);
        verify(screeningRepository).save(screening);
    }

    @Test
    void rejectsConflictingUpdateWithoutMutatingOrSavingExistingScreening() {
        LocalDateTime originalStart = screening.getStartTime();
        when(screeningRepository.findById(40L)).thenReturn(Optional.of(screening));
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(hallRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(hall));
        when(screeningRepository.existsByHallIdAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(
                30L, request.endTime(), request.startTime(), 40L)).thenReturn(true);

        assertThrows(ScreeningTimeConflictException.class, () -> screeningService.update(40L, request));

        assertEquals(originalStart, screening.getStartTime());
        verify(screeningRepository, never()).save(any());
    }

    @Test
    void returnsNotFoundForMissingScreening() {
        when(screeningRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ScreeningNotFoundException.class, () -> screeningService.findById(99L));

        verify(screeningRepository).findById(99L);
    }

    @Test
    void returnsEmptyListWhenNoScreeningsExist() {
        when(screeningRepository.findAll()).thenReturn(List.of());

        assertTrue(screeningService.findAll().isEmpty());

        verify(screeningRepository).findAll();
    }

    @Test
    void rejectsDeletionWhenScreeningHasSeatsWithoutDeleting() {
        when(screeningRepository.findById(40L)).thenReturn(Optional.of(screening));
        when(hallRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(hall));
        when(screeningSeatRepository.existsByScreeningId(40L)).thenReturn(true);

        assertThrows(ScreeningHasDependenciesException.class, () -> screeningService.delete(40L));

        verify(bookingRepository, never()).existsByScreeningId(any());
        verify(screeningRepository, never()).delete(any(Screening.class));
    }

    @Test
    void rejectsDeletionWhenScreeningHasBookingsWithoutDeleting() {
        when(screeningRepository.findById(40L)).thenReturn(Optional.of(screening));
        when(hallRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(hall));
        when(screeningSeatRepository.existsByScreeningId(40L)).thenReturn(false);
        when(bookingRepository.existsByScreeningId(40L)).thenReturn(true);

        assertThrows(ScreeningHasDependenciesException.class, () -> screeningService.delete(40L));

        verify(screeningRepository, never()).delete(any(Screening.class));
    }

    @Test
    void deletesScreeningWithoutDependents() {
        when(screeningRepository.findById(40L)).thenReturn(Optional.of(screening));
        when(hallRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(hall));
        when(screeningSeatRepository.existsByScreeningId(40L)).thenReturn(false);
        when(bookingRepository.existsByScreeningId(40L)).thenReturn(false);

        screeningService.delete(40L);

        verify(screeningRepository).delete(screening);
    }

    private ScreeningRequest request(Long movieId, Long hallId, int startHour, int endHour) {
        LocalDateTime start = LocalDateTime.of(2027, 1, 1, startHour, 0);
        LocalDateTime end = LocalDateTime.of(2027, 1, 1, endHour, 0);
        return new ScreeningRequest(movieId, hallId, start, end, new BigDecimal("25.00"));
    }
}
