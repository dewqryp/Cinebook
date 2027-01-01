package org.dewqryp.cinebook.mapper;

import org.dewqryp.cinebook.dto.response.bookingseat.BookingSeatResponse;
import org.dewqryp.cinebook.entity.BookingSeat;

public final class BookingSeatMapper {

    private BookingSeatMapper() {
    }

    public static BookingSeatResponse toBookingSeatResponse(BookingSeat bookingSeat) {
        return new BookingSeatResponse(
                bookingSeat.getId(),
                bookingSeat.getBooking().getId(),
                bookingSeat.getScreeningSeat().getId(),
                bookingSeat.getScreeningSeat().getSeat().getId(),
                bookingSeat.getScreeningSeat().getSeat().getRowNumber(),
                bookingSeat.getScreeningSeat().getSeat().getSeatNumber(),
                bookingSeat.getScreeningSeat().getStatus(),
                bookingSeat.getCreatedAt()
        );
    }
}
