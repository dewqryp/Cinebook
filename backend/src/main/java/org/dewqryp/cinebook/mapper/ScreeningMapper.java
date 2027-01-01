package org.dewqryp.cinebook.mapper;

import org.dewqryp.cinebook.dto.request.screening.ScreeningRequest;
import org.dewqryp.cinebook.dto.response.screening.ScreeningResponse;
import org.dewqryp.cinebook.entity.Hall;
import org.dewqryp.cinebook.entity.Movie;
import org.dewqryp.cinebook.entity.Screening;

public final class ScreeningMapper {

    private ScreeningMapper() {
    }

    public static Screening toScreening(ScreeningRequest request, Movie movie, Hall hall) {
        return new Screening(movie, hall, request.startTime(), request.endTime(), request.price());
    }

    public static void updateScreening(Screening screening, ScreeningRequest request, Movie movie, Hall hall) {
        screening.updateDetails(movie, hall, request.startTime(), request.endTime(), request.price());
    }

    public static ScreeningResponse toScreeningResponse(Screening screening) {
        return new ScreeningResponse(
                screening.getId(),
                screening.getMovie().getId(),
                screening.getMovie().getTitle(),
                screening.getHall().getId(),
                screening.getHall().getName(),
                screening.getStartTime(),
                screening.getEndTime(),
                screening.getPrice(),
                screening.getCreatedAt()
        );
    }
}
