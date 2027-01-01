package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.request.screeningseat.ScreeningSeatCreateRequest;
import org.dewqryp.cinebook.dto.response.screeningseat.ScreeningSeatResponse;
import org.dewqryp.cinebook.entity.ScreeningSeatStatus;
import org.dewqryp.cinebook.exception.ScreeningNotFoundException;
import org.dewqryp.cinebook.exception.ScreeningSeatAlreadyExistsException;
import org.dewqryp.cinebook.exception.ScreeningSeatNotFoundException;
import org.dewqryp.cinebook.exception.ScreeningSeatUnavailableException;
import org.dewqryp.cinebook.service.ScreeningSeatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ScreeningSeatController.class)
@WithMockUser
class ScreeningSeatControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private ScreeningSeatService screeningSeatService;

    private final ScreeningSeatCreateRequest request = new ScreeningSeatCreateRequest(7L, 6L);
    private final ScreeningSeatResponse response = new ScreeningSeatResponse(
            8L, 7L, 6L, 4, 5, ScreeningSeatStatus.AVAILABLE,
            LocalDateTime.of(2026, 12, 1, 9, 0));

    @Test
    void createsScreeningSeatAvailableToBook() throws Exception {
        when(screeningSeatService.create(request)).thenReturn(response);

        mockMvc.perform(post("/api/v1/screening-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.rowNumber").value(4));

        verify(screeningSeatService).create(request);
    }

    @Test
    void rejectsInvalidCreateRequestWithoutCallingService() throws Exception {
        ScreeningSeatCreateRequest invalid = new ScreeningSeatCreateRequest(0L, 6L);

        mockMvc.perform(post("/api/v1/screening-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(screeningSeatService, never()).create(any());
    }

    @Test
    void mapsDuplicatePairToConflict() throws Exception {
        when(screeningSeatService.create(request))
                .thenThrow(new ScreeningSeatAlreadyExistsException("Seat already registered"));

        mockMvc.perform(post("/api/v1/screening-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        verify(screeningSeatService).create(request);
    }

    @Test
    void getsScreeningSeatById() throws Exception {
        when(screeningSeatService.findById(8L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/screening-seats/8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.screeningId").value(7))
                .andExpect(jsonPath("$.seatId").value(6));

        verify(screeningSeatService).findById(8L);
    }

    @Test
    void mapsMissingScreeningToNotFoundForScreeningList() throws Exception {
        when(screeningSeatService.findAllByScreeningId(99L))
                .thenThrow(new ScreeningNotFoundException("Screening not found"));

        mockMvc.perform(get("/api/v1/screening-seats/screening/99"))
                .andExpect(status().isNotFound());

        verify(screeningSeatService).findAllByScreeningId(99L);
    }

    @Test
    void returnsEmptyScreeningSeatList() throws Exception {
        when(screeningSeatService.findAllByScreeningId(7L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/screening-seats/screening/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(screeningSeatService).findAllByScreeningId(7L);
    }

    @Test
    void deletesUnusedSeatWithNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/screening-seats/8"))
                .andExpect(status().isNoContent());

        verify(screeningSeatService).delete(8L);
    }

    @Test
    void mapsHeldSeatDeleteToConflict() throws Exception {
        doThrow(new ScreeningSeatUnavailableException("Only available seats may be removed"))
                .when(screeningSeatService).delete(8L);

        mockMvc.perform(delete("/api/v1/screening-seats/8"))
                .andExpect(status().isConflict());

        verify(screeningSeatService).delete(8L);
    }

    @Test
    void mapsMissingScreeningSeatDeleteToNotFound() throws Exception {
        doThrow(new ScreeningSeatNotFoundException("Screening seat not found"))
                .when(screeningSeatService).delete(99L);

        mockMvc.perform(delete("/api/v1/screening-seats/99"))
                .andExpect(status().isNotFound());

        verify(screeningSeatService).delete(99L);
    }

    @Test
    void rejectsNonPositivePathIdWithoutCallingService() throws Exception {
        mockMvc.perform(get("/api/v1/screening-seats/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(screeningSeatService);
    }
}
