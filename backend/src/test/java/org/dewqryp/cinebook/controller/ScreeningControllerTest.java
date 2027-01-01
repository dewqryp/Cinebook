package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.request.screening.ScreeningRequest;
import org.dewqryp.cinebook.dto.response.screening.ScreeningResponse;
import org.dewqryp.cinebook.exception.HallNotFoundException;
import org.dewqryp.cinebook.exception.ScreeningNotFoundException;
import org.dewqryp.cinebook.exception.ScreeningTimeConflictException;
import org.dewqryp.cinebook.service.ScreeningService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ScreeningController.class)
@WithMockUser
class ScreeningControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private ScreeningService screeningService;

    private final ScreeningRequest request = new ScreeningRequest(
            10L,
            20L,
            LocalDateTime.of(2027, 1, 1, 10, 0),
            LocalDateTime.of(2027, 1, 1, 12, 0),
            new BigDecimal("25.00"));

    private final ScreeningResponse response = new ScreeningResponse(
            1L, 10L, "A Movie", 20L, "Hall A",
            LocalDateTime.of(2027, 1, 1, 10, 0),
            LocalDateTime.of(2027, 1, 1, 12, 0),
            new BigDecimal("25.00"),
            LocalDateTime.of(2026, 12, 1, 9, 0));

    @Test
    void createsScreeningAndReturnsClientFields() throws Exception {
        when(screeningService.create(request)).thenReturn(response);

        mockMvc.perform(post("/api/v1/screenings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.movieTitle").value("A Movie"))
                .andExpect(jsonPath("$.hallName").value("Hall A"))
                .andExpect(jsonPath("$.price").value(25.00));

        verify(screeningService).create(request);
    }

    @Test
    void rejectsInvalidCreateRequestWithoutCallingService() throws Exception {
        ScreeningRequest invalid = new ScreeningRequest(
                0L, 20L, request.startTime(), request.endTime(), request.price());

        mockMvc.perform(post("/api/v1/screenings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(screeningService, never()).create(any());
    }

    @Test
    void getsScreeningById() throws Exception {
        when(screeningService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/screenings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movieId").value(10))
                .andExpect(jsonPath("$.startTime").exists());

        verify(screeningService).findById(1L);
    }

    @Test
    void rejectsNonPositivePathIdWithoutCallingService() throws Exception {
        mockMvc.perform(get("/api/v1/screenings/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(screeningService);
    }

    @Test
    void mapsMissingScreeningToNotFound() throws Exception {
        when(screeningService.findById(99L)).thenThrow(new ScreeningNotFoundException("Screening not found"));

        mockMvc.perform(get("/api/v1/screenings/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Screening not found"));

        verify(screeningService).findById(99L);
    }

    @Test
    void returnsEmptyScreeningList() throws Exception {
        when(screeningService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/screenings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(screeningService).findAll();
    }

    @Test
    void getsScreeningsByHall() throws Exception {
        when(screeningService.findAllByHallId(20L)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/screenings/hall/20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].hallId").value(20));

        verify(screeningService).findAllByHallId(20L);
    }

    @Test
    void mapsMissingHallToNotFound() throws Exception {
        when(screeningService.findAllByHallId(99L)).thenThrow(new HallNotFoundException("Hall not found"));

        mockMvc.perform(get("/api/v1/screenings/hall/99"))
                .andExpect(status().isNotFound());

        verify(screeningService).findAllByHallId(99L);
    }

    @Test
    void updatesScreening() throws Exception {
        when(screeningService.update(1L, request)).thenReturn(response);

        mockMvc.perform(put("/api/v1/screenings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(screeningService).update(1L, request);
    }

    @Test
    void mapsScheduleConflictToConflictResponse() throws Exception {
        when(screeningService.update(1L, request))
                .thenThrow(new ScreeningTimeConflictException("Screening overlaps another screening"));

        mockMvc.perform(put("/api/v1/screenings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        verify(screeningService).update(1L, request);
    }

    @Test
    void deletesScreeningWithNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/screenings/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(screeningService).delete(1L);
    }

    @Test
    void rejectsInvalidUpdateBodyWithoutCallingService() throws Exception {
        ScreeningRequest invalid = new ScreeningRequest(
                10L, 20L, request.startTime(), request.endTime(), new BigDecimal("0"));

        mockMvc.perform(put("/api/v1/screenings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(screeningService, never()).update(any(), any());
    }
}
