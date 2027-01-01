package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.request.cinema.CinemaCreateRequest;
import org.dewqryp.cinebook.dto.request.cinema.CinemaUpdateRequest;
import org.dewqryp.cinebook.dto.response.cinema.CinemaResponse;
import org.dewqryp.cinebook.exception.CinemaHasHallsException;
import org.dewqryp.cinebook.exception.CinemaNotFoundException;
import org.dewqryp.cinebook.service.CinemaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CinemaController.class)
public class CinemaControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private CinemaService cinemaService;
    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void shouldCreateCinemaSuccessfully() throws Exception {
        CinemaCreateRequest createRequest = new CinemaCreateRequest("Cinema", "Cinema Address");
        CinemaResponse cinemaResponse = new CinemaResponse(1L, "Cinema", "Cinema Address", LocalDateTime.now());
        when(cinemaService.createCinema(createRequest)).thenReturn(cinemaResponse);
        mockMvc.perform(post("/api/v1/cinemas").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1L)).andExpect(jsonPath("$.name").value("Cinema")).andExpect(jsonPath("$.address").value("Cinema Address"));
        verify(cinemaService).createCinema(createRequest);
    }

    @Test
    void shouldReturnBadRequestWhenCreateCinemaRequestIsInvalid() throws Exception {
        CinemaCreateRequest createRequest = new CinemaCreateRequest("", "Cinema Address");
        mockMvc.perform(post("/api/v1/cinemas").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest());
        verify(cinemaService, never()).createCinema(createRequest);
    }

    @Test
    void shouldRetrieveCinemaByIdSuccessfully() throws Exception {
        CinemaResponse cinemaResponse = new CinemaResponse(1L, "Cinema", "Cinema Address", LocalDateTime.now());
        when(cinemaService.findCinemaById(1L)).thenReturn(cinemaResponse);
        mockMvc.perform(get("/api/v1/cinemas/{id}", 1L)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1L)).andExpect(jsonPath("$.name").value("Cinema")).andExpect(jsonPath("$.address").value("Cinema Address"));
        verify(cinemaService).findCinemaById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenCinemaDoesNotExist() throws Exception {
        doThrow(new CinemaNotFoundException("Cinema not found")).when(cinemaService).findCinemaById(1L);
        mockMvc.perform(get("/api/v1/cinemas/{id}", 1L)).andExpect(status().isNotFound());
        verify(cinemaService).findCinemaById(1L);
    }

    @Test
    void shouldRetrieveAllCinemasSuccessfully() throws Exception {
        List<CinemaResponse> cinemasResponse = new ArrayList<>();
        cinemasResponse.add(new CinemaResponse(1L, "Cinema 1", "Cinema Address 1", LocalDateTime.now()));
        cinemasResponse.add(new CinemaResponse(2L, "Cinema 2", "Cinema Address 2", LocalDateTime.now()));
        when(cinemaService.findAllCinemas()).thenReturn(cinemasResponse);
        mockMvc.perform(get("/api/v1/cinemas"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Cinema 1"))
                .andExpect(jsonPath("$[0].address").value("Cinema Address 1"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].name").value("Cinema 2"))
                .andExpect(jsonPath("$[1].address").value("Cinema Address 2"))
                .andExpect(jsonPath("$.length()").value(2));
        verify(cinemaService).findAllCinemas();
    }

    @Test
    void shouldReturnEmptyListWhenNoCinemasFound() throws Exception {
        when(cinemaService.findAllCinemas()).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/v1/cinemas")).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        verify(cinemaService).findAllCinemas();
    }

    @Test
    void shouldUpdateCinemaSuccessfully() throws Exception {
        CinemaUpdateRequest updateRequest = new CinemaUpdateRequest("Updated Cinema", "Updated Address");
        CinemaResponse response = new CinemaResponse(1L, "Updated Cinema", "Updated Address", LocalDateTime.now());
        when(cinemaService.updateCinema(updateRequest, 1L)).thenReturn(response);
        mockMvc.perform(put("/api/v1/cinemas/{id}", 1L).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Updated Cinema"))
                .andExpect(jsonPath("$.address").value("Updated Address"));
        verify(cinemaService).updateCinema(updateRequest, 1L);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonExistentCinema() throws Exception {
        CinemaUpdateRequest updateRequest = new CinemaUpdateRequest("Updated Cinema", "Updated Address");
        doThrow(new CinemaNotFoundException("Cinema not found")).when(cinemaService).updateCinema(updateRequest, 1L);
        mockMvc.perform(put("/api/v1/cinemas/{id}", 1L).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
        verify(cinemaService).updateCinema(updateRequest, 1L);
    }

    @Test
    void shouldDeleteCinemaSuccessfully() throws Exception {
        mockMvc.perform(delete("/api/v1/cinemas/{id}", 1L)).andExpect(status().isNoContent()).andExpect(content().string(""));
        verify(cinemaService).deleteCinema(1L);
    }

    @Test
    void shouldNotDeleteCinemaWhenCinemaHasHalls() throws Exception {
        doThrow(new CinemaHasHallsException("Cinema has halls")).when(cinemaService).deleteCinema(1L);
        mockMvc.perform(delete("/api/v1/cinemas/{id}", 1L)).andExpect(status().isConflict());
        verify(cinemaService).deleteCinema(1L);
    }

    @ParameterizedTest
    @ValueSource(longs = {-1L, 0L})
    void shouldReturnBadRequestWhenCinemaIdIsNotPositive(Long id) throws Exception {
        mockMvc.perform(get("/api/v1/cinemas/{id}", id)).andExpect(status().isBadRequest());
        verify(cinemaService, never()).findCinemaById(id);
    }

    @Test
    void shouldNotUpdateCinemaWithInvalidRequest() throws Exception {
        CinemaUpdateRequest updateRequest = new CinemaUpdateRequest("", "Updated Address");
        mockMvc.perform(put("/api/v1/cinemas/{id}", 1L).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isBadRequest());
        verify(cinemaService, never()).updateCinema(updateRequest, 1L);
    }
}
