package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.request.hall.HallCreateRequest;
import org.dewqryp.cinebook.dto.request.hall.HallUpdateRequest;
import org.dewqryp.cinebook.dto.response.hall.HallResponse;
import org.dewqryp.cinebook.exception.HallHasDependenciesException;
import org.dewqryp.cinebook.exception.HallNotFoundException;
import org.dewqryp.cinebook.service.HallService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HallController.class)
public class HallControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private HallService hallService;

    @Test
    void shouldCreateHallSuccessfully() throws Exception {
        HallCreateRequest hallCreateRequest = new HallCreateRequest("Hall", 300, 1L);
        HallResponse hallResponse = new HallResponse(1L, hallCreateRequest.name(), hallCreateRequest.capacity(), hallCreateRequest.cinemaId(), LocalDateTime.now());
        when(hallService.createHall(hallCreateRequest)).thenReturn(hallResponse);
        mockMvc.perform(post("/api/v1/halls").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(hallCreateRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(hallResponse.id()))
                .andExpect(jsonPath("$.name").value(hallResponse.name()))
                .andExpect(jsonPath("$.capacity").value(hallResponse.capacity()))
                .andExpect(jsonPath("$.cinemaId").value(hallResponse.cinemaId()));

        verify(hallService).createHall(hallCreateRequest);
    }

    @Test
    void shouldReturnBadRequestWhenCreateHallRequestIsInvalid() throws Exception {
        HallCreateRequest createRequest = new HallCreateRequest("", 300, 1L);
        mockMvc.perform(post("/api/v1/halls").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest());

        verify(hallService, never()).createHall(createRequest);
    }

    @Test
    void shouldRetrieveHallByIdSuccessfully() throws Exception {
        HallResponse hallResponse = new HallResponse(1L, "Hall", 300, 1L, LocalDateTime.now());
        when(hallService.findHallById(1L)).thenReturn(hallResponse);
        mockMvc.perform(get("/api/v1/halls/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(hallResponse.id()))
                .andExpect(jsonPath("$.name").value(hallResponse.name()))
                .andExpect(jsonPath("$.capacity").value(hallResponse.capacity()))
                .andExpect(jsonPath("$.cinemaId").value(hallResponse.cinemaId()));

        verify(hallService).findHallById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenHallDoesNotExist() throws Exception {
        doThrow(new HallNotFoundException("Hall not found"))
                .when(hallService).findHallById(1L);
        mockMvc.perform(get("/api/v1/halls/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(hallService).findHallById(1L);
    }

    @Test
    void shouldReturnAllHalls() throws Exception {
        HallResponse hall1 = new HallResponse(1L, "Hall 1", 300, 1L, LocalDateTime.now());
        HallResponse hall2 = new HallResponse(2L, "Hall 2", 400, 1L, LocalDateTime.now());
        when(hallService.findAllHalls()).thenReturn(List.of(hall1, hall2));
        mockMvc.perform(get("/api/v1/halls").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(hall1.id()))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value(hall1.name()))
                .andExpect(jsonPath("$[0].capacity").value(hall1.capacity()))
                .andExpect(jsonPath("$[0].cinemaId").value(hall1.cinemaId()))
                .andExpect(jsonPath("$[1].id").value(hall2.id()))
                .andExpect(jsonPath("$[1].name").value(hall2.name()))
                .andExpect(jsonPath("$[1].capacity").value(hall2.capacity()))
                .andExpect(jsonPath("$[1].cinemaId").value(hall2.cinemaId()));

        verify(hallService).findAllHalls();
    }

    @Test
    void shouldReturnEmptyListWhenHallListIsEmpty() throws Exception {
        when(hallService.findAllHalls()).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/v1/halls").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0))
                .andExpect(jsonPath("$").isEmpty());

        verify(hallService).findAllHalls();
    }

    @Test
    void shouldRetrieveHallsByCinemaIdSuccessfully() throws Exception {
        HallResponse hall1 = new HallResponse(1L, "Hall 1", 300, 1L, LocalDateTime.now());
        HallResponse hall2 = new HallResponse(2L, "Hall 2", 400, 1L, LocalDateTime.now());
        when(hallService.findAllHallsByCinemaId(1L)).thenReturn(List.of(hall1, hall2));
        mockMvc.perform(get("/api/v1/halls/cinema/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(hall1.id()))
                .andExpect(jsonPath("$[0].name").value(hall1.name()))
                .andExpect(jsonPath("$[0].capacity").value(hall1.capacity()))
                .andExpect(jsonPath("$[0].cinemaId").value(hall1.cinemaId()))
                .andExpect(jsonPath("$[1].id").value(hall2.id()))
                .andExpect(jsonPath("$[1].name").value(hall2.name()))
                .andExpect(jsonPath("$[1].capacity").value(hall2.capacity()))
                .andExpect(jsonPath("$[1].cinemaId").value(hall2.cinemaId()));

        verify(hallService).findAllHallsByCinemaId(1L);
    }

    @Test
    void shouldUpdateHallSuccessfully() throws Exception {
        HallUpdateRequest hallUpdateRequest = new HallUpdateRequest("Updated Hall", 100, 1L);
        HallResponse response = new HallResponse(1L, hallUpdateRequest.name(), hallUpdateRequest.capacity(), hallUpdateRequest.cinemaId(), LocalDateTime.now());
        when(hallService.updateHall(1L, hallUpdateRequest)).thenReturn(response);
        mockMvc.perform(put("/api/v1/halls/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(hallUpdateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.id()))
                .andExpect(jsonPath("$.name").value(response.name()))
                .andExpect(jsonPath("$.capacity").value(response.capacity()))
                .andExpect(jsonPath("$.cinemaId").value(response.cinemaId()));

        verify(hallService).updateHall(1L, hallUpdateRequest);
    }

    @Test
    void shouldReturnBadRequestWhenUpdateHall() throws Exception {
        HallUpdateRequest hallUpdateRequest = new HallUpdateRequest("", 100, 1L);

        mockMvc.perform(put("/api/v1/halls/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(hallUpdateRequest)))
                .andExpect(status().isBadRequest());

        verify(hallService, never()).updateHall(1L, hallUpdateRequest);
    }

    @Test
    void shouldDeleteHallSuccessfully() throws Exception {
        mockMvc.perform(delete("/api/v1/halls/{id}", 1L)).andExpect(status().isNoContent()).andExpect(content().string(""));

        verify(hallService).deleteHall(1L);
    }

    @Test
    void shouldNotDeleteHallWithDependencies() throws Exception {
        doThrow(new HallHasDependenciesException("Hall has dependencies")).when(hallService).deleteHall(1L);
        mockMvc.perform(delete("/api/v1/halls/{id}", 1L)).andExpect(status().isConflict());
        verify(hallService).deleteHall(1L);
    }

    @ParameterizedTest
    @ValueSource(longs = {-1L, 0L})
    void shouldNotGetHallWithInvalidId(Long id) throws Exception {
        mockMvc.perform(get("/api/v1/halls/{id}", id)).andExpect(status().isBadRequest());
        verify(hallService, never()).findHallById(id);
    }

    @ParameterizedTest
    @ValueSource(longs = {-1L, 0L})
    void shouldNotGetHallWithInvalidCinemaId(Long cinemaId) throws Exception {
        mockMvc.perform(get("/api/v1/halls/cinema/{cinemaId}", cinemaId)).andExpect(status().isBadRequest());
        verify(hallService, never()).findAllHallsByCinemaId(cinemaId);
    }


}
