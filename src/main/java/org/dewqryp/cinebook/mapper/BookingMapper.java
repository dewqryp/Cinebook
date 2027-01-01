package org.dewqryp.cinebook.mapper;

import org.dewqryp.cinebook.dto.response.booking.BookingResponse;
import org.dewqryp.cinebook.entity.Booking;

public final class BookingMapper {

    private BookingMapper() {
    }

    public static BookingResponse toBookingResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getBookingNumber(),
                booking.getScreening().getId(),
                booking.getScreening().getMovie().getId(),
                booking.getScreening().getMovie().getTitle(),
                booking.getScreening().getHall().getId(),
                booking.getScreening().getHall().getName(),
                booking.getScreening().getStartTime(),
                booking.getScreening().getEndTime(),
                booking.getTotalPrice(),
                booking.getStatus(),
                booking.getExpiresAt(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }
}
