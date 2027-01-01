package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.response.bookingseat.BookingSeatResponse;
import org.dewqryp.cinebook.entity.ScreeningSeatStatus;
import org.dewqryp.cinebook.exception.BookingNotFoundException;
import org.dewqryp.cinebook.exception.BookingSeatNotFoundException;
import org.dewqryp.cinebook.service.BookingSeatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingSeatController.class)
class BookingSeatControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private BookingSeatService bookingSeatService;

    private final BookingSeatResponse response = new BookingSeatResponse(
            9L, 8L, 7L, 6L, 1, 1, ScreeningSeatStatus.HELD,
            LocalDateTime.of(2027, 1, 1, 10, 0));

    @Test
    void getsCurrentUsersBookingSeat() throws Exception {
        when(bookingSeatService.findById("owner@example.com", 9L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/booking-seats/9").principal(() -> "owner@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(8))
                .andExpect(jsonPath("$.seatStatus").value("HELD"));

        verify(bookingSeatService).findById("owner@example.com", 9L);
    }

    @Test
    void hidesForeignBookingSeatAsNotFound() throws Exception {
        when(bookingSeatService.findById("owner@example.com", 99L))
                .thenThrow(new BookingSeatNotFoundException("Booking seat not found"));

        mockMvc.perform(get("/api/v1/booking-seats/99").principal(() -> "owner@example.com"))
                .andExpect(status().isNotFound());

        verify(bookingSeatService).findById("owner@example.com", 99L);
    }

    @Test
    void returnsEmptySeatsForCurrentUsersBooking() throws Exception {
        when(bookingSeatService.findAllByBookingId("owner@example.com", 8L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/booking-seats/booking/8").principal(() -> "owner@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(bookingSeatService).findAllByBookingId("owner@example.com", 8L);
    }

    @Test
    void hidesForeignBookingWhenListingItsSeats() throws Exception {
        when(bookingSeatService.findAllByBookingId("owner@example.com", 99L))
                .thenThrow(new BookingNotFoundException("Booking not found"));

        mockMvc.perform(get("/api/v1/booking-seats/booking/99").principal(() -> "owner@example.com"))
                .andExpect(status().isNotFound());

        verify(bookingSeatService).findAllByBookingId("owner@example.com", 99L);
    }
}
