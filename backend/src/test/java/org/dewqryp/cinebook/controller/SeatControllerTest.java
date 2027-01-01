
package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.request.seat.SeatCreateRequest;
import org.dewqryp.cinebook.dto.request.seat.SeatUpdateRequest;
import org.dewqryp.cinebook.dto.response.seat.SeatResponse;
import org.dewqryp.cinebook.exception.HallNotFoundException;
import org.dewqryp.cinebook.exception.SeatHasDependenciesException;
import org.dewqryp.cinebook.exception.SeatNotFoundException;
import org.dewqryp.cinebook.exception.SeatWithThisPositionAlreadyExistsException;
import org.dewqryp.cinebook.service.SeatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SeatController.class)
class SeatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SeatService seatService;

    private SeatResponse createSeatResponse() {
        return new SeatResponse(
                1L,
                5,
                10,
                1L,
                LocalDateTime.of(2026, 1, 1, 12, 0)
        );
    }

    @Test
    void shouldCreateSeat() throws Exception {
        SeatCreateRequest request = new SeatCreateRequest(5, 10, 1L);

        when(seatService.createSeat(any(SeatCreateRequest.class)))
                .thenReturn(createSeatResponse());

        mockMvc.perform(post("/api/v1/seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rowNumber").value(5))
                .andExpect(jsonPath("$.seatNumber").value(10))
                .andExpect(jsonPath("$.hallId").value(1));

        verify(seatService).createSeat(any(SeatCreateRequest.class));
    }

    @Test
    void shouldReturn400WhenCreateRequestIsInvalid() throws Exception {
        SeatCreateRequest request = new SeatCreateRequest(0, 10, 1L);

        mockMvc.perform(post("/api/v1/seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(seatService);
    }

    @Test
    void shouldFindSeatById() throws Exception {
        when(seatService.findSeatById(1L)).thenReturn(createSeatResponse());

        mockMvc.perform(get("/api/v1/seats/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rowNumber").value(5))
                .andExpect(jsonPath("$.seatNumber").value(10))
                .andExpect(jsonPath("$.hallId").value(1));

        verify(seatService).findSeatById(1L);
    }

    @Test
    void shouldReturn404WhenSeatNotFound() throws Exception {
        when(seatService.findSeatById(1L))
                .thenThrow(new SeatNotFoundException("Seat not found"));

        mockMvc.perform(get("/api/v1/seats/1"))
                .andExpect(status().isNotFound());

        verify(seatService).findSeatById(1L);
    }

    @Test
    void shouldFindAllSeats() throws Exception {
        when(seatService.findAllSeats())
                .thenReturn(List.of(createSeatResponse()));

        mockMvc.perform(get("/api/v1/seats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));

        verify(seatService).findAllSeats();
    }

    @Test
    void shouldReturnEmptyListWhenNoSeatsExist() throws Exception {
        when(seatService.findAllSeats()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/seats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(seatService).findAllSeats();
    }

    @Test
    void shouldFindAllSeatsByHallId() throws Exception {
        when(seatService.findAllSeatsByHallId(1L))
                .thenReturn(List.of(createSeatResponse()));

        mockMvc.perform(get("/api/v1/seats/hall/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].hallId").value(1));

        verify(seatService).findAllSeatsByHallId(1L);
    }

    @Test
    void shouldReturn404WhenHallNotFound() throws Exception {
        when(seatService.findAllSeatsByHallId(1L))
                .thenThrow(new HallNotFoundException("Hall not found"));

        mockMvc.perform(get("/api/v1/seats/hall/1"))
                .andExpect(status().isNotFound());

        verify(seatService).findAllSeatsByHallId(1L);
    }

    @Test
    void shouldUpdateSeat() throws Exception {
        SeatUpdateRequest request = new SeatUpdateRequest(6, 11);

        SeatResponse updatedResponse = new SeatResponse(
                1L, 6, 11, 1L,
                LocalDateTime.of(2026, 1, 1, 12, 0)
        );

        when(seatService.updateSeat(eq(1L), any(SeatUpdateRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/v1/seats/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rowNumber").value(6))
                .andExpect(jsonPath("$.seatNumber").value(11));

        verify(seatService).updateSeat(eq(1L), any(SeatUpdateRequest.class));
    }

    @Test
    void shouldReturn404WhenSeatNotFoundOnUpdate() throws Exception {
        SeatUpdateRequest request = new SeatUpdateRequest(6, 11);

        when(seatService.updateSeat(eq(1L), any(SeatUpdateRequest.class)))
                .thenThrow(new SeatNotFoundException("Seat not found"));

        mockMvc.perform(put("/api/v1/seats/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

        verify(seatService).updateSeat(eq(1L), any(SeatUpdateRequest.class));
    }

    @Test
    void shouldDeleteSeat() throws Exception {
        doNothing().when(seatService).deleteSeat(1L);

        mockMvc.perform(delete("/api/v1/seats/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(seatService).deleteSeat(1L);
    }

    @Test
    void shouldReturn404WhenSeatNotFoundOnDelete() throws Exception {
        doThrow(new SeatNotFoundException("Seat not found"))
                .when(seatService).deleteSeat(1L);

        mockMvc.perform(delete("/api/v1/seats/1"))
                .andExpect(status().isNotFound());

        verify(seatService).deleteSeat(1L);
    }

    @Test
    void shouldReturn409WhenSeatPositionAlreadyExists() throws Exception {
        SeatCreateRequest request = new SeatCreateRequest(5, 10, 1L);

        when(seatService.createSeat(any(SeatCreateRequest.class)))
                .thenThrow(new SeatWithThisPositionAlreadyExistsException(
                        "Seat position already exists"
                ));

        mockMvc.perform(post("/api/v1/seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        verify(seatService).createSeat(any(SeatCreateRequest.class));
    }

    @Test
    void shouldReturn409WhenSeatHasDependencies() throws Exception {
        doThrow(new SeatHasDependenciesException("Seat has dependencies"))
                .when(seatService).deleteSeat(1L);

        mockMvc.perform(delete("/api/v1/seats/1"))
                .andExpect(status().isConflict());

        verify(seatService).deleteSeat(1L);
    }


}
