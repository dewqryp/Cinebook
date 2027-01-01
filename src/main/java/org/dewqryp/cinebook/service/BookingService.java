package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.booking.BookingCreateRequest;
import org.dewqryp.cinebook.dto.response.booking.BookingResponse;
import org.dewqryp.cinebook.entity.*;
import org.dewqryp.cinebook.exception.*;
import org.dewqryp.cinebook.mapper.BookingMapper;
import org.dewqryp.cinebook.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingService {

    private static final BigDecimal MAX_BOOKING_TOTAL = new BigDecimal("99999.99");

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ScreeningRepository screeningRepository;
    private final ScreeningSeatRepository screeningSeatRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    @Transactional
    public BookingResponse create(String principalEmail, BookingCreateRequest request) {
        LocalDateTime now = LocalDateTime.now(clock);
        expireOverdueBookings(now);
        User user = findUser(principalEmail);
        Screening screening = screeningRepository.findById(request.screeningId())
                .orElseThrow(() -> new ScreeningNotFoundException("Screening not found"));

        List<Long> requestedIds = request.screeningSeatIds();
        if (requestedIds == null || requestedIds.isEmpty()
                || new HashSet<>(requestedIds).size() != requestedIds.size()) {
            throw new InvalidBookingRequestException("At least one unique screening seat is required");
        }

        List<Long> sortedIds = requestedIds.stream().sorted().toList();
        List<ScreeningSeat> lockedSeats = screeningSeatRepository.findAllByIdInForUpdate(sortedIds);
        if (lockedSeats.size() != sortedIds.size()) {
            throw new ScreeningSeatNotFoundException("One or more screening seats do not exist");
        }
        if (lockedSeats.stream().anyMatch(seat -> !seat.getScreening().getId().equals(screening.getId()))) {
            throw new BookingSeatScreeningMismatchException("All selected seats must belong to the requested screening");
        }
        if (lockedSeats.stream().anyMatch(seat -> seat.getStatus() != ScreeningSeatStatus.AVAILABLE)) {
            throw new ScreeningSeatUnavailableException("One or more selected seats are not available");
        }

        BigDecimal totalPrice = screening.getPrice().multiply(BigDecimal.valueOf(lockedSeats.size()));
        if (totalPrice.signum() <= 0 || totalPrice.compareTo(MAX_BOOKING_TOTAL) > 0) {
            throw new InvalidBookingRequestException("Booking total is outside the supported amount range");
        }

        Booking booking = new Booking(user, screening, now.plusMinutes(10), totalPrice, now);
        Booking savedBooking = bookingRepository.save(booking);
        for (ScreeningSeat screeningSeat : lockedSeats) {
            screeningSeat.hold();
        }
        bookingSeatRepository.saveAll(lockedSeats.stream()
                .map(screeningSeat -> new BookingSeat(savedBooking, screeningSeat))
                .toList());

        return BookingMapper.toBookingResponse(savedBooking);
    }

    public BookingResponse findById(String principalEmail, Long bookingId) {
        User user = findUser(principalEmail);
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, user.getId())
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));
        return BookingMapper.toBookingResponse(booking);
    }

    public List<BookingResponse> findAll(String principalEmail) {
        User user = findUser(principalEmail);
        return bookingRepository.findAllByUserId(user.getId()).stream()
                .map(BookingMapper::toBookingResponse)
                .toList();
    }

    @Transactional
    public BookingResponse cancel(String principalEmail, Long bookingId) {
        User user = findUser(principalEmail);
        Booking booking = bookingRepository.findByIdAndUserIdForUpdate(bookingId, user.getId())
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));
        LocalDateTime now = LocalDateTime.now(clock);

        if (booking.getStatus() == BookingStatus.PENDING && !booking.getExpiresAt().isAfter(now)) {
            booking.expire(now);
            releaseSeats(booking, BookingStatus.PENDING);
            return BookingMapper.toBookingResponse(booking);
        }
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingCancellationException("Booking cannot be cancelled");
        }
        if (now.isAfter(booking.getScreening().getStartTime().minusHours(2))) {
            throw new BookingCancellationException("Cancellation is only allowed until two hours before the screening");
        }

        BookingStatus previousStatus = booking.getStatus();
        booking.cancel(now);
        releaseSeats(booking, previousStatus);
        return BookingMapper.toBookingResponse(booking);
    }

    @Transactional
    public int expireOverdueBookings() {
        return expireOverdueBookings(LocalDateTime.now(clock));
    }

    private int expireOverdueBookings(LocalDateTime now) {
        List<Booking> overdueBookings = bookingRepository.findExpiredBookingsForUpdate(BookingStatus.PENDING, now);
        for (Booking booking : overdueBookings) {
            booking.expire(now);
            releaseSeats(booking, BookingStatus.PENDING);
        }
        return overdueBookings.size();
    }

    private void releaseSeats(Booking booking, BookingStatus previousStatus) {
        List<BookingSeat> bookingSeats = bookingSeatRepository.findAllByBookingId(booking.getId());
        List<Long> ids = bookingSeats.stream()
                .map(bookingSeat -> bookingSeat.getScreeningSeat().getId())
                .sorted()
                .toList();
        if (ids.isEmpty()) {
            return;
        }

        List<ScreeningSeat> lockedSeats = screeningSeatRepository.findAllByIdInForUpdate(ids);
        if (lockedSeats.size() != ids.size()) {
            throw new IllegalStateException("A booking references a missing screening seat");
        }
        for (ScreeningSeat screeningSeat : lockedSeats) {
            if (previousStatus == BookingStatus.PENDING) {
                screeningSeat.releaseHold();
            } else {
                screeningSeat.releaseBookedSeat();
            }
        }
    }

    private User findUser(String principalEmail) {
        if (principalEmail == null || principalEmail.isBlank()) {
            throw new UserNotFoundException("Authenticated user not found");
        }
        String normalizedEmail = principalEmail.trim().toLowerCase(Locale.ROOT);
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UserNotFoundException("Authenticated user not found"));
    }
}
