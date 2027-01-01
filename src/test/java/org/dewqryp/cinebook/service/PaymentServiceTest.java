package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.payment.PaymentCreateRequest;
import org.dewqryp.cinebook.dto.response.payment.PaymentResponse;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private static final String EMAIL = "owner@example.com";
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 1, 10, 0);

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private UserRepository userRepository;

    private PaymentService paymentService;
    private User user;
    private Booking booking;
    private Payment payment;
    private PaymentCreateRequest request;

    @BeforeEach
    void setUp() {
        paymentService = newService(NOW);
        user = new User(EMAIL, "encoded", "First", "Last");
        ReflectionTestUtils.setField(user, "id", 1L);
        Movie movie = new Movie("A Movie", "Description", 120, AgeRating.PG_13);
        ReflectionTestUtils.setField(movie, "id", 2L);
        Cinema cinema = new Cinema("A Cinema", "Address");
        Hall hall = new Hall("Hall A", 100, cinema);
        Screening screening = new Screening(movie, hall, NOW.plusHours(2), NOW.plusHours(4),
                new BigDecimal("25.00"));
        ReflectionTestUtils.setField(screening, "id", 5L);
        booking = new Booking(user, screening, NOW.plusMinutes(10),
                new BigDecimal("25.00"), NOW);
        ReflectionTestUtils.setField(booking, "id", 8L);
        ReflectionTestUtils.setField(booking, "bookingNumber", "booking-8");
        payment = new Payment(booking, new BigDecimal("25.00"), PaymentStatus.PENDING);
        ReflectionTestUtils.setField(payment, "id", 9L);
        ReflectionTestUtils.setField(payment, "transactionId", "transaction-9");
        ReflectionTestUtils.setField(payment, "createdAt", NOW);
        ReflectionTestUtils.setField(payment, "updatedAt", NOW);
        request = new PaymentCreateRequest(8L, new BigDecimal("25.00"));
    }

    @Test
    void createsPendingPaymentAtBookingAmount() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.existsByBookingIdAndStatus(8L, PaymentStatus.APPROVED)).thenReturn(false);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 9L);
            ReflectionTestUtils.setField(saved, "createdAt", NOW);
            ReflectionTestUtils.setField(saved, "updatedAt", NOW);
            return saved;
        });

        PaymentResponse response = paymentService.create(EMAIL, request);

        assertEquals(9L, response.id());
        assertEquals(8L, response.bookingId());
        assertEquals(new BigDecimal("25.00"), response.amount());
        assertEquals(PaymentStatus.PENDING, response.status());
        assertNotNull(response.transactionId());
        verify(bookingRepository).findByIdAndUserIdForUpdate(8L, 1L);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void acceptsEquivalentDecimalScaleAndStoresBookingAmount() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.existsByBookingIdAndStatus(8L, PaymentStatus.APPROVED)).thenReturn(false);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response = paymentService.create(
                EMAIL, new PaymentCreateRequest(8L, new BigDecimal("25.0")));

        assertEquals(new BigDecimal("25.00"), response.amount());
    }

    @Test
    void rejectsUnknownUserWithoutLookingUpBooking() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> paymentService.create(EMAIL, request));

        verifyNoInteractions(bookingRepository, paymentRepository);
    }

    @Test
    void hidesMissingOrForeignBookingWithoutCreatingPayment() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () -> paymentService.create(EMAIL, request));

        verifyNoInteractions(paymentRepository);
    }

    @Test
    void rejectsMismatchedAmountBeforeCheckingPaymentStatusOrSaving() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));

        assertThrows(PaymentAmountMismatchException.class,
                () -> paymentService.create(EMAIL, new PaymentCreateRequest(8L, new BigDecimal("24.99"))));

        verifyNoInteractions(paymentRepository);
    }

    @Test
    void rejectsExpiredBookingAtExactExpiryBoundary() {
        paymentService = newService(NOW.plusMinutes(10));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.existsByBookingIdAndStatus(8L, PaymentStatus.APPROVED)).thenReturn(false);

        assertThrows(PaymentNotAllowedException.class, () -> paymentService.create(EMAIL, request));

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void rejectsCancelledBookingWithoutCreatingPayment() {
        booking.cancel(NOW);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.existsByBookingIdAndStatus(8L, PaymentStatus.APPROVED)).thenReturn(false);

        assertThrows(PaymentNotAllowedException.class, () -> paymentService.create(EMAIL, request));

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void rejectsRepeatedSuccessfulPayment() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.existsByBookingIdAndStatus(8L, PaymentStatus.APPROVED)).thenReturn(true);

        assertThrows(PaymentAlreadyCompletedException.class,
                () -> paymentService.create(EMAIL, request));

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void rejectsPaymentForConfirmedBooking() {
        booking.confirm(NOW);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserIdForUpdate(8L, 1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.existsByBookingIdAndStatus(8L, PaymentStatus.APPROVED)).thenReturn(false);

        assertThrows(PaymentAlreadyCompletedException.class,
                () -> paymentService.create(EMAIL, request));

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void returnsOwnedPayment() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(paymentRepository.findById(9L)).thenReturn(Optional.of(payment));

        PaymentResponse response = paymentService.findById(EMAIL, 9L);

        assertEquals("transaction-9", response.transactionId());
        assertEquals(PaymentStatus.PENDING, response.status());
    }

    @Test
    void hidesForeignPaymentAsNotFound() {
        User otherUser = new User("other@example.com", "encoded", "Other", "User");
        ReflectionTestUtils.setField(otherUser, "id", 2L);
        Booking foreignBooking = new Booking(otherUser, booking.getScreening(), booking.getExpiresAt(),
                booking.getTotalPrice(), NOW);
        Payment foreignPayment = new Payment(foreignBooking, booking.getTotalPrice(), PaymentStatus.PENDING);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(paymentRepository.findById(9L)).thenReturn(Optional.of(foreignPayment));

        assertThrows(PaymentNotFoundException.class, () -> paymentService.findById(EMAIL, 9L));
    }

    @Test
    void rejectsUnknownPayment() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PaymentNotFoundException.class, () -> paymentService.findById(EMAIL, 99L));
    }

    @Test
    void returnsEmptyPaymentsForOwnedBooking() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserId(8L, 1L)).thenReturn(Optional.of(booking));
        when(paymentRepository.findAllByBookingId(8L)).thenReturn(List.of());

        assertTrue(paymentService.findAllByBookingId(EMAIL, 8L).isEmpty());

        verify(paymentRepository).findAllByBookingId(8L);
    }

    @Test
    void hidesForeignBookingWhenListingPayments() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(bookingRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () -> paymentService.findAllByBookingId(EMAIL, 99L));

        verify(paymentRepository, never()).findAllByBookingId(any());
    }

    private PaymentService newService(LocalDateTime now) {
        Clock clock = Clock.fixed(now.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new PaymentService(paymentRepository, bookingRepository, userRepository, clock);
    }
}
