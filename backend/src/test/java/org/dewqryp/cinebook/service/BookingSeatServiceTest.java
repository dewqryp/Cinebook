package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.response.bookingseat.BookingSeatResponse;
import org.dewqryp.cinebook.entity.*;
import org.dewqryp.cinebook.exception.BookingNotFoundException;
import org.dewqryp.cinebook.exception.BookingSeatNotFoundException;
import org.dewqryp.cinebook.repository.BookingRepository;
import org.dewqryp.cinebook.repository.BookingSeatRepository;
import org.dewqryp.cinebook.repository.UserRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingSeatServiceTest {

    @Mock
    private BookingSeatRepository bookingSeatRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private BookingSeatService bookingSeatService;

    private User owner;
    private Booking booking;
    private BookingSeat bookingSeat;

    @BeforeEach
    void setUp() {
        owner = new User("owner@example.com", "encoded", "First", "Last");
        ReflectionTestUtils.setField(owner, "id", 1L);
        Movie movie = new Movie("A Movie", "Description", 120, AgeRating.PG_13);
        ReflectionTestUtils.setField(movie, "id", 2L);
        Cinema cinema = new Cinema("A Cinema", "Address");
        ReflectionTestUtils.setField(cinema, "id", 3L);
        Hall hall = new Hall("Hall A", 100, cinema);
        ReflectionTestUtils.setField(hall, "id", 4L);
        Screening screening = new Screening(movie, hall,
                LocalDateTime.of(2027, 1, 1, 12, 0),
                LocalDateTime.of(2027, 1, 1, 14, 0),
                new BigDecimal("25.00"));
        ReflectionTestUtils.setField(screening, "id", 5L);
        booking = new Booking(owner, screening, LocalDateTime.of(2027, 1, 1, 10, 10),
                new BigDecimal("25.00"), LocalDateTime.of(2027, 1, 1, 10, 0));
        ReflectionTestUtils.setField(booking, "id", 8L);
        Seat seat = new Seat(1, 1, hall);
        ReflectionTestUtils.setField(seat, "id", 6L);
        ScreeningSeat screeningSeat = new ScreeningSeat(screening, seat, ScreeningSeatStatus.HELD);
        ReflectionTestUtils.setField(screeningSeat, "id", 7L);
        bookingSeat = new BookingSeat(booking, screeningSeat);
        ReflectionTestUtils.setField(bookingSeat, "id", 9L);
        ReflectionTestUtils.setField(bookingSeat, "createdAt", LocalDateTime.of(2027, 1, 1, 10, 0));
    }

    @Test
    void returnsBookingSeatWhenOwnedByAuthenticatedUser() {
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(bookingSeatRepository.findById(9L)).thenReturn(Optional.of(bookingSeat));

        BookingSeatResponse response = bookingSeatService.findById("OWNER@example.com", 9L);

        assertEquals(8L, response.bookingId());
        assertEquals(6L, response.seatId());
        assertEquals(ScreeningSeatStatus.HELD, response.seatStatus());
        verify(bookingSeatRepository).findById(9L);
    }

    @Test
    void hidesBookingSeatOwnedByAnotherUser() {
        User otherUser = new User("other@example.com", "encoded", "Other", "User");
        ReflectionTestUtils.setField(otherUser, "id", 2L);
        Booking foreignBooking = new Booking(otherUser, booking.getScreening(), booking.getExpiresAt(),
                booking.getTotalPrice(), LocalDateTime.of(2027, 1, 1, 10, 0));
        ReflectionTestUtils.setField(foreignBooking, "id", 80L);
        BookingSeat foreignSeat = new BookingSeat(foreignBooking, bookingSeat.getScreeningSeat());
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(bookingSeatRepository.findById(9L)).thenReturn(Optional.of(foreignSeat));

        assertThrows(BookingSeatNotFoundException.class,
                () -> bookingSeatService.findById("owner@example.com", 9L));

        verify(bookingSeatRepository).findById(9L);
    }

    @Test
    void rejectsMissingBookingSeat() {
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(bookingSeatRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BookingSeatNotFoundException.class,
                () -> bookingSeatService.findById("owner@example.com", 99L));
    }

    @Test
    void returnsEmptySeatListForOwnedBooking() {
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(bookingRepository.findByIdAndUserId(8L, 1L)).thenReturn(Optional.of(booking));
        when(bookingSeatRepository.findAllByBookingId(8L)).thenReturn(List.of());

        assertTrue(bookingSeatService.findAllByBookingId("owner@example.com", 8L).isEmpty());

        verify(bookingRepository).findByIdAndUserId(8L, 1L);
        verify(bookingSeatRepository).findAllByBookingId(8L);
    }

    @Test
    void rejectsListingSeatsForForeignBookingWithoutSeatQuery() {
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(bookingRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class,
                () -> bookingSeatService.findAllByBookingId("owner@example.com", 99L));

        verify(bookingSeatRepository, never()).findAllByBookingId(any());
    }
}
