package org.dewqryp.cinebook.service;

import org.dewqryp.cinebook.entity.User;
import org.dewqryp.cinebook.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CinebookUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CinebookUserDetailsService userDetailsService;

    @Test
    void loadsPersistedUserByNormalizedEmail() {
        User user = new User("guest@example.com", "encoded", "First", "Last");
        when(userRepository.findByEmail("guest@example.com")).thenReturn(Optional.of(user));

        assertEquals(user, userDetailsService.loadUserByUsername(" Guest@Example.com "));

        verify(userRepository).findByEmail("guest@example.com");
    }

    @Test
    void rejectsUnknownEmail() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing@example.com"));

        verify(userRepository).findByEmail("missing@example.com");
    }
}
