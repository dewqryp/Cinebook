package org.dewqryp.cinebook.controller;

import org.dewqryp.cinebook.dto.request.user.UserChangePasswordRequest;
import org.dewqryp.cinebook.dto.request.user.UserRegisterRequest;
import org.dewqryp.cinebook.dto.request.user.UserUpdateRequest;
import org.dewqryp.cinebook.dto.response.user.UserResponse;
import org.dewqryp.cinebook.exception.EmailInUseException;
import org.dewqryp.cinebook.exception.UserHasBookingsException;
import org.dewqryp.cinebook.exception.UserNotFoundException;
import org.dewqryp.cinebook.service.UserService;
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

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private UserService userService;

    private final UserResponse response = new UserResponse(
            1L, "owner@example.com", "First", "Last",
            LocalDateTime.of(2027, 1, 1, 9, 0));

    @Test
    void registersAndReturnsNoPasswordField() throws Exception {
        UserRegisterRequest request = new UserRegisterRequest(
                "owner@example.com", "password-123", "First", "Last");
        when(userService.register(request)).thenReturn(response);

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("owner@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userService).register(request);
    }

    @Test
    void rejectsInvalidRegistrationWithoutCallingService() throws Exception {
        UserRegisterRequest invalid = new UserRegisterRequest(
                "not-an-email", "short", "First", "Last");

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).register(any());
    }

    @Test
    void mapsDuplicateRegistrationToConflict() throws Exception {
        UserRegisterRequest request = new UserRegisterRequest(
                "owner@example.com", "password-123", "First", "Last");
        when(userService.register(request)).thenThrow(new EmailInUseException("Email already in use"));

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        verify(userService).register(request);
    }

    @Test
    void retrievesUserById() throws Exception {
        when(userService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("owner@example.com"));

        verify(userService).findById(1L);
    }

    @Test
    void mapsMissingUserToNotFound() throws Exception {
        when(userService.findById(99L)).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/v1/users/99"))
                .andExpect(status().isNotFound());

        verify(userService).findById(99L);
    }

    @Test
    void returnsEmptyUserList() throws Exception {
        when(userService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(userService).findAll();
    }

    @Test
    void updatesProfileForAuthenticatedPrincipal() throws Exception {
        UserUpdateRequest request = new UserUpdateRequest("New", "Name");
        UserResponse updated = new UserResponse(1L, "owner@example.com", "New", "Name", response.createdAt());
        when(userService.updateProfile("owner@example.com", "owner@example.com", request)).thenReturn(updated);

        mockMvc.perform(put("/api/v1/users/profile/owner@example.com")
                        .principal(() -> "owner@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("New"));

        verify(userService).updateProfile("owner@example.com", "owner@example.com", request);
    }

    @Test
    void changesPasswordUsingAuthenticatedPrincipal() throws Exception {
        UserChangePasswordRequest request = new UserChangePasswordRequest("old-password", "new-password");
        when(userService.changePassword("owner@example.com", "owner@example.com", request)).thenReturn(response);

        mockMvc.perform(patch("/api/v1/users/password/owner@example.com")
                        .principal(() -> "owner@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(userService).changePassword("owner@example.com", "owner@example.com", request);
    }

    @Test
    void rejectsInvalidProfileBodyWithoutCallingService() throws Exception {
        UserUpdateRequest invalid = new UserUpdateRequest("", "Name");

        mockMvc.perform(put("/api/v1/users/profile/owner@example.com")
                        .principal(() -> "owner@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).updateProfile(any(), any(), any());
    }

    @Test
    void preventsDeletingUserWithBookings() throws Exception {
        doThrow(new UserHasBookingsException("User has booking history")).when(userService).deleteById(1L);

        mockMvc.perform(delete("/api/v1/users/1"))
                .andExpect(status().isConflict());

        verify(userService).deleteById(1L);
    }

    @Test
    void deletesUserWithNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteById(1L);
    }

    @Test
    void rejectsNonPositivePathIdWithoutCallingService() throws Exception {
        mockMvc.perform(get("/api/v1/users/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }
}
