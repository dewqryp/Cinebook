
package org.dewqryp.cinebook.mapper;

import org.dewqryp.cinebook.dto.request.seat.SeatCreateRequest;
import org.dewqryp.cinebook.dto.request.seat.SeatUpdateRequest;
import org.dewqryp.cinebook.dto.response.seat.SeatResponse;
import org.dewqryp.cinebook.entity.Hall;
import org.dewqryp.cinebook.entity.Seat;

public class SeatMapper {

    private SeatMapper() {
    }

    public static SeatResponse toSeatResponse(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getRowNumber(),
                seat.getSeatNumber(),
                seat.getHall().getId(),
                seat.getCreatedAt()
        );
    }

    public static Seat toSeat(SeatCreateRequest request, Hall hall) {
        return new Seat(
                request.rowNumber(),
                request.seatNumber(),
                hall
        );
    }

    public static void updateSeat(Seat seat, SeatUpdateRequest request) {
        seat.updateCoordinates(request.rowNumber(), request.seatNumber());
    }
}
