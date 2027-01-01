package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.dto.request.user.UserChangePasswordRequest;
import org.dewqryp.cinebook.dto.request.user.UserRegisterRequest;
import org.dewqryp.cinebook.dto.request.user.UserUpdateRequest;
import org.dewqryp.cinebook.dto.response.user.UserResponse;
import org.dewqryp.cinebook.entity.User;
import org.dewqryp.cinebook.exception.EmailInUseException;
import org.dewqryp.cinebook.exception.IncorrectPasswordException;
import org.dewqryp.cinebook.exception.UserHasBookingsException;
import org.dewqryp.cinebook.exception.UserNotFoundException;
import org.dewqryp.cinebook.repository.BookingRepository;
import org.dewqryp.cinebook.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("owner@example.com", "encoded-old", "Old", "Name");
        ReflectionTestUtils.setField(user, "id", 1L);
    }

    @Test
    void registersWithNormalizedEmailAndEncodedPassword() {
        UserRegisterRequest request = new UserRegisterRequest(
                " Owner@Example.com ", "password-123", "First", "Last");
        when(userRepository.existsByEmail("owner@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password-123")).thenReturn("encoded-new");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.register(request);

        assertEquals("owner@example.com", response.email());
        assertEquals("First", response.firstName());
        assertEquals("Last", response.secondName());
        verify(userRepository).existsByEmail("owner@example.com");
        verify(passwordEncoder).encode("password-123");
        verify(userRepository).save(argThat(saved ->
                saved.getEmail().equals("owner@example.com") && saved.getPassword().equals("encoded-new")));
    }

    @Test
    void rejectsDuplicateNormalizedEmailWithoutEncodingOrSaving() {
        when(userRepository.existsByEmail("owner@example.com")).thenReturn(true);

        assertThrows(EmailInUseException.class, () -> userService.register(
                new UserRegisterRequest(" OWNER@example.com ", "password-123", "First", "Last")));

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void findsUserByNormalizedEmail() {
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(user));

        assertEquals("owner@example.com", userService.findByEmail(" OWNER@Example.com ").email());
    }

    @Test
    void rejectsUnknownEmail() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findByEmail("missing@example.com"));
    }

    @Test
    void rejectsUnknownId() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findById(99L));
    }

    @Test
    void returnsEmptyUsersWhenNoneExist() {
        when(userRepository.findAll()).thenReturn(List.of());

        assertTrue(userService.findAll().isEmpty());

        verify(userRepository).findAll();
    }

    @Test
    void updatesOwnProfileWhenPathEmailMatchesPrincipalIgnoringCase() {
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserResponse response = userService.updateProfile(
                "owner@example.com", "OWNER@example.com", new UserUpdateRequest("New", "Name"));

        assertEquals("New", response.firstName());
        assertEquals("Name", response.secondName());
        verify(userRepository).save(user);
    }

    @Test
    void hidesAttemptToUpdateAnotherUsersProfileBeforeRepositoryAccess() {
        assertThrows(UserNotFoundException.class,
                () -> userService.updateProfile("owner@example.com", "other@example.com",
                        new UserUpdateRequest("New", "Name")));

        verifyNoInteractions(userRepository);
    }

    @Test
    void rejectsIncorrectOldPasswordWithoutSaving() {
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-old", "encoded-old")).thenReturn(false);

        assertThrows(IncorrectPasswordException.class,
                () -> userService.changePassword("owner@example.com", "owner@example.com",
                        new UserChangePasswordRequest("wrong-old", "password-new")));

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void rejectsReusingCurrentPasswordWithoutSaving() {
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current-password", "encoded-old")).thenReturn(true);

        assertThrows(IncorrectPasswordException.class,
                () -> userService.changePassword("owner@example.com", "owner@example.com",
                        new UserChangePasswordRequest("current-password", "current-password")));

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void changesPasswordOnlyAfterBothChecksPass() {
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current-password", "encoded-old")).thenReturn(true);
        when(passwordEncoder.matches("new-password", "encoded-old")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-new");
        when(userRepository.save(user)).thenReturn(user);

        userService.changePassword("owner@example.com", "owner@example.com",
                new UserChangePasswordRequest("current-password", "new-password"));

        assertEquals("encoded-new", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void rejectsPasswordChangeForAnotherUsersEmailWithoutLoadingUser() {
        assertThrows(UserNotFoundException.class,
                () -> userService.changePassword("owner@example.com", "other@example.com",
                        new UserChangePasswordRequest("current-password", "new-password")));

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void deletesUserWithoutBookingHistory() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookingRepository.existsByUserId(1L)).thenReturn(false);

        userService.deleteById(1L);

        verify(userRepository).delete(user);
    }

    @Test
    void preventsDeletingUserWithBookingHistory() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookingRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(UserHasBookingsException.class, () -> userService.deleteById(1L));

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void rejectsDeletingUnknownUserWithoutCheckingBookings() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteById(99L));

        verifyNoInteractions(bookingRepository);
        verify(userRepository, never()).delete(any(User.class));
    }
}
