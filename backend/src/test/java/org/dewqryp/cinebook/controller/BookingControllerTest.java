package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.request.booking.BookingCreateRequest;
import org.dewqryp.cinebook.dto.response.booking.BookingResponse;
import org.dewqryp.cinebook.entity.BookingStatus;
import org.dewqryp.cinebook.exception.BookingCancellationException;
import org.dewqryp.cinebook.exception.BookingNotFoundException;
import org.dewqryp.cinebook.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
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

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private BookingService bookingService;

    private final BookingCreateRequest request = new BookingCreateRequest(5L, List.of(7L));
    private final BookingResponse response = new BookingResponse(
            8L, "booking-8", 5L, 2L, "A Movie", 4L, "Hall A",
            LocalDateTime.of(2027, 1, 1, 12, 0),
            LocalDateTime.of(2027, 1, 1, 14, 0),
            new BigDecimal("25.00"), BookingStatus.PENDING,
            LocalDateTime.of(2027, 1, 1, 10, 10),
            LocalDateTime.of(2027, 1, 1, 10, 0),
            LocalDateTime.of(2027, 1, 1, 10, 0));

    @Test
    void createsBookingUsingAuthenticatedPrincipalAndNoClientUserId() throws Exception {
        when(bookingService.create("owner@example.com", request)).thenReturn(response);

        mockMvc.perform(post("/api/v1/bookings").principal(() -> "owner@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.expiresAt").exists())
                .andExpect(jsonPath("$.totalPrice").value(25.00))
                .andExpect(jsonPath("$.user").doesNotExist());

        verify(bookingService).create("owner@example.com", request);
    }

    @Test
    void rejectsEmptySeatListWithoutCallingService() throws Exception {
        BookingCreateRequest invalid = new BookingCreateRequest(5L, List.of());

        mockMvc.perform(post("/api/v1/bookings").principal(() -> "owner@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(bookingService, never()).create(any(), any());
    }

    @Test
    void getsCurrentUsersBooking() throws Exception {
        when(bookingService.findById("owner@example.com", 8L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/bookings/8").principal(() -> "owner@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingNumber").value("booking-8"));

        verify(bookingService).findById("owner@example.com", 8L);
    }

    @Test
    void mapsMissingOrForeignBookingToNotFound() throws Exception {
        when(bookingService.findById("owner@example.com", 99L))
                .thenThrow(new BookingNotFoundException("Booking not found"));

        mockMvc.perform(get("/api/v1/bookings/99").principal(() -> "owner@example.com"))
                .andExpect(status().isNotFound());

        verify(bookingService).findById("owner@example.com", 99L);
    }

    @Test
    void returnsEmptyBookingListForCurrentUser() throws Exception {
        when(bookingService.findAll("owner@example.com")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/bookings").principal(() -> "owner@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(bookingService).findAll("owner@example.com");
    }

    @Test
    void cancelsCurrentUsersBooking() throws Exception {
        BookingResponse cancelled = new BookingResponse(
                response.id(), response.bookingNumber(), response.screeningId(), response.movieId(),
                response.movieTitle(), response.hallId(), response.hallName(),
                response.screeningStartTime(), response.screeningEndTime(), response.totalPrice(),
                BookingStatus.CANCELLED, response.expiresAt(), response.createdAt(), response.updatedAt());
        when(bookingService.cancel("owner@example.com", 8L)).thenReturn(cancelled);

        mockMvc.perform(post("/api/v1/bookings/8/cancel").principal(() -> "owner@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(bookingService).cancel("owner@example.com", 8L);
    }

    @Test
    void mapsCancellationRuleViolationToConflict() throws Exception {
        when(bookingService.cancel("owner@example.com", 8L))
                .thenThrow(new BookingCancellationException("Cancellation deadline passed"));

        mockMvc.perform(post("/api/v1/bookings/8/cancel").principal(() -> "owner@example.com"))
                .andExpect(status().isConflict());

        verify(bookingService).cancel("owner@example.com", 8L);
    }

    @Test
    void rejectsNonPositiveBookingIdWithoutCallingService() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/0").principal(() -> "owner@example.com"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingService);
    }
}
