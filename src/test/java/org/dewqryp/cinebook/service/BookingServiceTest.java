package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.booking.BookingCreateRequest;
import org.dewqryp.cinebook.dto.response.booking.BookingResponse;
import org.dewqryp.cinebook.entity.*;
import org.dewqryp.cinebook.exception.*;
import org.dewqryp.cinebook.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    private static final String EMAIL = "owner@example.com";
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 1, 10, 0);

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private BookingSeatRepository bookingSeatRepository;
    @Mock
    private ScreeningRepository screeningRepository;
    @Mock
    private ScreeningSeatRepository screeningSeatRepository;
    @Mock
    private UserRepository userRepository;

    private BookingService bookingService;
    private User user;
    private Screening screening;
    private ScreeningSeat screeningSeat;
    private BookingCreateRequest request;

    @BeforeEach
    void setUp() {
        bookingService = newService(NOW);

        user = new User(EMAIL, "encoded", "First", "Last");
        ReflectionTestUtils.setField(user, "id", 1L);
        Movie movie = new Movie("A Movie", "Description", 120, AgeRating.PG_13);
        ReflectionTestUtils.setField(movie, "id", 2L);
        Cinema cinema = new Cinema("A Cinema", "Address");
        ReflectionTestUtils.setField(cinema, "id", 3L);
        Hall hall = new Hall("Hall A", 300, cinema);
        ReflectionTestUtils.setField(hall, "id", 4L);
        screening = new Screening(movie, hall, NOW.plusHours(2), NOW.plusHours(4), new BigDecimal("25.00"));
        ReflectionTestUtils.setField(screening, "id", 5L);
        Seat seat = new Seat(1, 1, hall);
        ReflectionTestUtils.setField(seat, "id", 6L);
        screeningSeat = new ScreeningSeat(screening, seat, ScreeningSeatStatus.AVAILABLE);
        ReflectionTestUtils.setField(screeningSeat, "id", 7L);
        request = new BookingCreateRequest(5L, List.of(7L));
    }

    @Test
    void createsPendingBookingWithTenMinuteHoldAndLocksSeats() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(screeningRepository.findById(5L)).thenReturn(Optional.of(screening));
        when(screeningSeatRepository.findAllByIdInForUpdate(List.of(7L))).thenReturn(List.of(screeningSeat));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 8L);
            ReflectionTestUtils.setField(saved, "bookingNumber", "booking-8");
            ReflectionTestUtils.setField(saved, "createdAt", NOW);
            ReflectionTestUtils.setField(saved, "updatedAt", NOW);
            return saved;
        });

        BookingResponse response = bookingService.create(EMAIL, request);

        assertEquals(8L, response.id());
        assertEquals("booking-8", response.bookingNumber());
        assertEquals(BookingStatus.PENDING, response.status());
        assertEquals(new BigDecimal("25.00"), response.totalPrice());
        assertEquals(NOW.plusMinutes(10), response.expiresAt());
        assertEquals(ScreeningSeatStatus.HELD, screeningSeat.getStatus());
        verify(bookingRepository).save(any(Booking.class));
        verify(bookingSeatRepository).saveAll(any());
        verify(screeningSeatRepository).findAllByIdInForUpdate(List.of(7L));
    }

    @Test
    void rejectsUnknownAuthenticatedUserBeforeLoadingScreening() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> bookingService.create(EMAIL, request));

        verifyNoInteractions(screeningRepository, screeningSeatRepository, bookingSeatRepository);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void rejectsUnknownScreeningWithoutLockingSeats() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(screeningRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ScreeningNotFoundException.class, () -> bookingService.create(EMAIL, request));

        verifyNoInteractions(screeningSeatRepository, bookingSeatRepository);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void rejectsDuplicateSeatIdsBeforeLockingOrSaving() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(screeningRepository.findById(5L)).thenReturn(Optional.of(screening));
        BookingCreateRequest duplicateRequest = new BookingCreateRequest(5L, List.of(7L, 7L));

        assertThrows(InvalidBookingRequestException.class,
                () -> bookingService.create(EMAIL, duplicateRequest));

        verify(screeningSeatRepository, never()).findAllByIdInForUpdate(any());
        verify(bookingRepository, never()).save(any());
        verify(bookingSeatRepository, never()).saveAll(any());
    }

    @Test
    void rejectsMissingScreeningSeatWithoutSavingBooking() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(screeningRepository.findById(5L)).thenReturn(Optional.of(screening));
        when(screeningSeatRepository.findAllByIdInForUpdate(List.of(7L))).thenReturn(List.of());

        assertThrows(ScreeningSeatNotFoundException.class,
                () -> bookingService.create(EMAIL, request));

        verify(bookingRepository, never()).save(any());
        verify(bookingSeatRepository, never()).saveAll(any());
    }

    @Test
    void rejectsSeatAssignedToAnotherScreening() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(screeningRepository.findById(5L)).thenReturn(Optional.of(screening));
        Screening otherScreening = new Screening(screening.getMovie(), screening.getHall(),
                NOW.plusHours(5), NOW.plusHours(7), screening.getPrice());
        ReflectionTestUtils.setField(otherScreening, "id", 50L);
        ScreeningSeat foreignSeat = new ScreeningSeat(otherScreening, screeningSeat.getSeat(),
                ScreeningSeatStatus.AVAILABLE);
        ReflectionTestUtils.setField(foreignSeat, "id", 70L);
        when(screeningSeatRepository.findAllByIdInForUpdate(List.of(70L))).thenReturn(List.of(foreignSeat));

        assertThrows(BookingSeatScreeningMismatchException.class,
                () -> bookingService.create(EMAIL, new BookingCreateRequest(5L, List.of(70L))));

        verify(bookingRepository, never()).save(any());
        verify(bookingSeatRepository, never()).saveAll(any());
    }

    @Test
    void rejectsUnavailableSeatWithoutSavingBooking() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(screeningRepository.findById(5L)).thenReturn(Optional.of(screening));
        ScreeningSeat bookedSeat = new ScreeningSeat(screening, screeningSeat.getSeat(), ScreeningSeatStatus.BOOKED);
        ReflectionTestUtils.setField(bookedSeat, "id", 7L);
        when(screeningSeatRepository.findAllByIdInForUpdate(List.of(7L))).thenReturn(List.of(bookedSeat));

        assertThrows(ScreeningSeatUnavailableException.class,
                () -> bookingService.create(EMAIL, request));

        verify(bookingRepository, never()).save(any());
        verify(bookingSeatRepository, never()).saveAll(any());
    }

    @Test
    void rejectsTotalAboveBookingEntityLimitWithoutChangingSeatStatus() {
        screening.updateDetails(screening.getMovie(), screening.getHall(), screening.getStartTime(),
                screening.getEndTime(), new BigDecimal("500.00"));
        List<Long> ids = new ArrayList<>();
        List<ScreeningSeat> seats = new ArrayList<>();
        for (long id = 100; id < 301; id++) {
            ids.add(id);
            Seat seat = new Seat(1, (int) ((id - 99) % 100) + 1, screening.getHall());
            ReflectionTestUtils.setField(seat, "id", id + 1000);
            ScreeningSeat screeningSeat = new ScreeningSeat(screening, seat, ScreeningSeatStatus.AVAILABLE);
            ReflectionTestUtils.setField(screeningSeat, "id", id);
            seats.add(screeningSeat);
        }
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(screeningRepository.findById(5L)).thenReturn(Optional.of(screening));
        when(screeningSeatRepository.findAllByIdInForUpdate(ids)).thenReturn(seats);

        assertThrows(InvalidBookingRequestException.class,
                () -> bookingService.create(EMAIL, new BookingCreateRequest(5L, ids)));

        assertEquals(ScreeningSeatStatus.AVAILABLE, seats.getFirst().getStatus());
        verify(bookingRepository, never()).save(any());
        verify(bookingSeatRepository, never()).saveAll(any());
    }

    @Test
    void returnsOnlyCurrentUsersBookingsAndAllowsEmptyCollection() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findAllByUserId(1L)).thenReturn(List.of());

        assertTrue(bookingService.findAll(EMAIL).isEmpty());

        verify(bookingRepository).findAllByUserId(1L);
    }

    @Test
    void hidesBookingNotOwnedByAuthenticatedUser() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () -> bookingService.findById(EMAIL, 99L));

        verify(bookingRepository).findByIdAndUserId(99L, 1L);
    }

    @Test
    void allowsCancellationExactlyTwoHoursBeforeScreeningAndReleasesHold() {
        Booking booking = pendingBooking();
        ScreeningSeat heldSeat = heldSeat();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));
        when(bookingSeatRepository.findAllByBookingId(8L)).thenReturn(List.of(bookingSeat(booking, heldSeat)));
        when(screeningSeatRepository.findAllByIdInForUpdate(List.of(7L))).thenReturn(List.of(heldSeat));

        BookingResponse response = bookingService.cancel(EMAIL, 8L);

        assertEquals(BookingStatus.CANCELLED, response.status());
        assertEquals(ScreeningSeatStatus.AVAILABLE, heldSeat.getStatus());
        verify(screeningSeatRepository).findAllByIdInForUpdate(List.of(7L));
    }

    @Test
    void rejectsCancellationAfterTwoHourCutoffWithoutReleasingSeats() {
        bookingService = newService(NOW.plusSeconds(1));
        Booking booking = pendingBooking();
        ScreeningSeat heldSeat = heldSeat();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));

        assertThrows(BookingCancellationException.class, () -> bookingService.cancel(EMAIL, 8L));

        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertEquals(ScreeningSeatStatus.HELD, heldSeat.getStatus());
        verifyNoInteractions(bookingSeatRepository, screeningSeatRepository);
    }

    @Test
    void expiresOverduePendingBookingAndReleasesItsHoldWhenCancellationIsRequested() {
        bookingService = newService(NOW.plusMinutes(11));
        Booking booking = pendingBooking();
        ScreeningSeat heldSeat = heldSeat();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));
        when(bookingSeatRepository.findAllByBookingId(8L)).thenReturn(List.of(bookingSeat(booking, heldSeat)));
        when(screeningSeatRepository.findAllByIdInForUpdate(List.of(7L))).thenReturn(List.of(heldSeat));

        BookingResponse response = bookingService.cancel(EMAIL, 8L);

        assertEquals(BookingStatus.EXPIRED, response.status());
        assertEquals(ScreeningSeatStatus.AVAILABLE, heldSeat.getStatus());
    }

    @Test
    void expiresOverduePendingBookingsInBackgroundJobOperation() {
        bookingService = newService(NOW.plusMinutes(11));
        Booking booking = pendingBooking();
        ScreeningSeat heldSeat = heldSeat();
        when(bookingRepository.findExpiredBookingsForUpdate(BookingStatus.PENDING, NOW.plusMinutes(11)))
                .thenReturn(List.of(booking));
        when(bookingSeatRepository.findAllByBookingId(8L)).thenReturn(List.of(bookingSeat(booking, heldSeat)));
        when(screeningSeatRepository.findAllByIdInForUpdate(List.of(7L))).thenReturn(List.of(heldSeat));

        int expiredCount = bookingService.expireOverdueBookings();

        assertEquals(1, expiredCount);
        assertEquals(BookingStatus.EXPIRED, booking.getStatus());
        assertEquals(ScreeningSeatStatus.AVAILABLE, heldSeat.getStatus());
        verify(bookingRepository).findExpiredBookingsForUpdate(BookingStatus.PENDING, NOW.plusMinutes(11));
    }

    private BookingService newService(LocalDateTime now) {
        Clock clock = Clock.fixed(now.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new BookingService(bookingRepository, bookingSeatRepository, screeningRepository,
                screeningSeatRepository, userRepository, clock);
    }

    private Booking pendingBooking() {
        Booking booking = new Booking(user, screening, NOW.plusMinutes(10),
                new BigDecimal("25.00"), NOW);
        ReflectionTestUtils.setField(booking, "id", 8L);
        ReflectionTestUtils.setField(booking, "bookingNumber", "booking-8");
        ReflectionTestUtils.setField(booking, "createdAt", NOW);
        ReflectionTestUtils.setField(booking, "updatedAt", NOW);
        return booking;
    }

    private ScreeningSeat heldSeat() {
        ScreeningSeat seat = new ScreeningSeat(screening, screeningSeat.getSeat(), ScreeningSeatStatus.HELD);
        ReflectionTestUtils.setField(seat, "id", 7L);
        return seat;
    }

    private BookingSeat bookingSeat(Booking booking, ScreeningSeat seat) {
        BookingSeat bookingSeat = new BookingSeat(booking, seat);
        ReflectionTestUtils.setField(bookingSeat, "id", 9L);
        return bookingSeat;
    }
}
