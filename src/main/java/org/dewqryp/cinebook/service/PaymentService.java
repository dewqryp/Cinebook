package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.payment.PaymentCreateRequest;
import org.dewqryp.cinebook.dto.response.payment.PaymentResponse;
import org.dewqryp.cinebook.entity.*;
import org.dewqryp.cinebook.exception.*;
import org.dewqryp.cinebook.mapper.PaymentMapper;
import org.dewqryp.cinebook.repository.BookingRepository;
import org.dewqryp.cinebook.repository.PaymentRepository;
import org.dewqryp.cinebook.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    @Transactional
    public PaymentResponse create(String principalEmail, PaymentCreateRequest request) {
        User user = findUser(principalEmail);
        Booking booking = bookingRepository.findByIdAndUserIdForUpdate(request.bookingId(), user.getId())
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (request.amount().compareTo(booking.getTotalPrice()) != 0) {
            throw new PaymentAmountMismatchException("Payment amount must match the booking total");
        }
        if (paymentRepository.existsByBookingIdAndStatus(booking.getId(), PaymentStatus.APPROVED)
                || booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new PaymentAlreadyCompletedException("Booking has already been paid");
        }
        if (booking.getStatus() != BookingStatus.PENDING
                || !booking.getExpiresAt().isAfter(LocalDateTime.now(clock))) {
            throw new PaymentNotAllowedException("Payment is not allowed for an expired or cancelled booking");
        }

        Payment payment = new Payment(booking, booking.getTotalPrice(), PaymentStatus.PENDING);
        return PaymentMapper.toPaymentResponse(paymentRepository.save(payment));
    }

    public PaymentResponse findById(String principalEmail, Long paymentId) {
        User user = findUser(principalEmail);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found"));
        if (!payment.getBooking().getUser().getId().equals(user.getId())) {
            throw new PaymentNotFoundException("Payment not found");
        }
        return PaymentMapper.toPaymentResponse(payment);
    }

    public List<PaymentResponse> findAllByBookingId(String principalEmail, Long bookingId) {
        User user = findUser(principalEmail);
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, user.getId())
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));
        return paymentRepository.findAllByBookingId(booking.getId()).stream()
                .map(PaymentMapper::toPaymentResponse)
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
