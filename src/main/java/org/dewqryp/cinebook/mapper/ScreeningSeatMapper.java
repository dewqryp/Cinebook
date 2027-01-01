package org.dewqryp.cinebook.mapper;

import org.dewqryp.cinebook.dto.response.screeningseat.ScreeningSeatResponse;
import org.dewqryp.cinebook.entity.ScreeningSeat;

public final class ScreeningSeatMapper {

    private ScreeningSeatMapper() {
    }

    public static ScreeningSeatResponse toScreeningSeatResponse(ScreeningSeat screeningSeat) {
        return new ScreeningSeatResponse(
                screeningSeat.getId(),
                screeningSeat.getScreening().getId(),
                screeningSeat.getSeat().getId(),
                screeningSeat.getSeat().getRowNumber(),
                screeningSeat.getSeat().getSeatNumber(),
                screeningSeat.getStatus(),
                screeningSeat.getCreatedAt()
        );
    }
}
