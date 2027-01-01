package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.response.bookingseat.BookingSeatResponse;
import org.dewqryp.cinebook.entity.Booking;
import org.dewqryp.cinebook.entity.BookingSeat;
import org.dewqryp.cinebook.entity.User;
import org.dewqryp.cinebook.exception.BookingNotFoundException;
import org.dewqryp.cinebook.exception.BookingSeatNotFoundException;
import org.dewqryp.cinebook.exception.UserNotFoundException;
import org.dewqryp.cinebook.mapper.BookingSeatMapper;
import org.dewqryp.cinebook.repository.BookingRepository;
import org.dewqryp.cinebook.repository.BookingSeatRepository;
import org.dewqryp.cinebook.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingSeatService {

    private final BookingSeatRepository bookingSeatRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public BookingSeatResponse findById(String principalEmail, Long bookingSeatId) {
        User user = findUser(principalEmail);
        BookingSeat bookingSeat = bookingSeatRepository.findById(bookingSeatId)
                .orElseThrow(() -> new BookingSeatNotFoundException("Booking seat not found"));
        if (!bookingSeat.getBooking().getUser().getId().equals(user.getId())) {
            throw new BookingSeatNotFoundException("Booking seat not found");
        }
        return BookingSeatMapper.toBookingSeatResponse(bookingSeat);
    }

    public List<BookingSeatResponse> findAllByBookingId(String principalEmail, Long bookingId) {
        User user = findUser(principalEmail);
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, user.getId())
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));
        return bookingSeatRepository.findAllByBookingId(booking.getId()).stream()
                .map(BookingSeatMapper::toBookingSeatResponse)
                .toList();
    }

    private User findUser(String principalEmail) {
        if (principalEmail == null || principalEmail.isBlank()) {
            throw new UserNotFoundException("Authenticated user not found");
        }
        return userRepository.findByEmail(principalEmail.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UserNotFoundException("Authenticated user not found"));
    }
}
