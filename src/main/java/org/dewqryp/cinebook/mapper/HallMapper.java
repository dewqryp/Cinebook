package org.dewqryp.cinebook.mapper;

import org.dewqryp.cinebook.dto.request.hall.HallCreateRequest;
import org.dewqryp.cinebook.dto.request.hall.HallUpdateRequest;
import org.dewqryp.cinebook.dto.response.hall.HallResponse;
import org.dewqryp.cinebook.entity.Cinema;
import org.dewqryp.cinebook.entity.Hall;

public class HallMapper {
    private HallMapper() {
    }

    public static HallResponse toHallResponse(Hall hall) {
        return new HallResponse(
                hall.getId(),
                hall.getName(),
                hall.getCapacity(),
                hall.getCinema().getId(),
                hall.getCreatedAt()
        );
    }

    public static Hall toHall(HallCreateRequest request, Cinema cinema) {
        return new Hall(
                request.name().trim(),
                request.capacity(),
                cinema
        );
    }

    public static void updateHall(Hall hall, HallUpdateRequest request, Cinema cinema) {
        hall.setName(request.name().trim());
        hall.setCapacity(request.capacity());
        hall.setCinema(cinema);
    }
}
