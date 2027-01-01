package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.request.payment.PaymentCreateRequest;
import org.dewqryp.cinebook.dto.response.payment.PaymentResponse;
import org.dewqryp.cinebook.entity.PaymentStatus;
import org.dewqryp.cinebook.exception.BookingNotFoundException;
import org.dewqryp.cinebook.exception.PaymentAmountMismatchException;
import org.dewqryp.cinebook.exception.PaymentNotAllowedException;
import org.dewqryp.cinebook.exception.PaymentNotFoundException;
import org.dewqryp.cinebook.service.PaymentService;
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

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private PaymentService paymentService;

    private final PaymentCreateRequest request = new PaymentCreateRequest(8L, new BigDecimal("25.00"));
    private final PaymentResponse response = new PaymentResponse(
            9L, 8L, new BigDecimal("25.00"), PaymentStatus.PENDING, "transaction-9",
            LocalDateTime.of(2027, 1, 1, 10, 0),
            LocalDateTime.of(2027, 1, 1, 10, 0));

    @Test
    void createsPendingPaymentUsingAuthenticatedPrincipal() throws Exception {
        when(paymentService.create("owner@example.com", request)).thenReturn(response);

        mockMvc.perform(post("/api/v1/payments").principal(() -> "owner@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingId").value(8))
                .andExpect(jsonPath("$.amount").value(25.00))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.transactionId").value("transaction-9"));

        verify(paymentService).create("owner@example.com", request);
    }

    @Test
    void rejectsInvalidCreateBodyWithoutCallingService() throws Exception {
        PaymentCreateRequest invalid = new PaymentCreateRequest(0L, BigDecimal.ZERO);

        mockMvc.perform(post("/api/v1/payments").principal(() -> "owner@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(paymentService, never()).create(any(), any());
    }

    @Test
    void mapsAmountMismatchToBadRequest() throws Exception {
        when(paymentService.create("owner@example.com", request))
                .thenThrow(new PaymentAmountMismatchException("Amount must match booking total"));

        mockMvc.perform(post("/api/v1/payments").principal(() -> "owner@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(paymentService).create("owner@example.com", request);
    }

    @Test
    void mapsExpiredBookingToConflict() throws Exception {
        when(paymentService.create("owner@example.com", request))
                .thenThrow(new PaymentNotAllowedException("Booking is expired"));

        mockMvc.perform(post("/api/v1/payments").principal(() -> "owner@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        verify(paymentService).create("owner@example.com", request);
    }

    @Test
    void getsPaymentForCurrentUser() throws Exception {
        when(paymentService.findById("owner@example.com", 9L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/payments/9").principal(() -> "owner@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(paymentService).findById("owner@example.com", 9L);
    }

    @Test
    void hidesForeignOrMissingPaymentAsNotFound() throws Exception {
        when(paymentService.findById("owner@example.com", 99L))
                .thenThrow(new PaymentNotFoundException("Payment not found"));

        mockMvc.perform(get("/api/v1/payments/99").principal(() -> "owner@example.com"))
                .andExpect(status().isNotFound());

        verify(paymentService).findById("owner@example.com", 99L);
    }

    @Test
    void returnsEmptyPaymentsForCurrentUsersBooking() throws Exception {
        when(paymentService.findAllByBookingId("owner@example.com", 8L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/payments/booking/8").principal(() -> "owner@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(paymentService).findAllByBookingId("owner@example.com", 8L);
    }

    @Test
    void hidesPaymentsForForeignBooking() throws Exception {
        when(paymentService.findAllByBookingId("owner@example.com", 99L))
                .thenThrow(new BookingNotFoundException("Booking not found"));

        mockMvc.perform(get("/api/v1/payments/booking/99").principal(() -> "owner@example.com"))
                .andExpect(status().isNotFound());

        verify(paymentService).findAllByBookingId("owner@example.com", 99L);
    }

    @Test
    void rejectsNonPositivePaymentPathIdWithoutCallingService() throws Exception {
        mockMvc.perform(get("/api/v1/payments/0").principal(() -> "owner@example.com"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(paymentService);
    }
}
