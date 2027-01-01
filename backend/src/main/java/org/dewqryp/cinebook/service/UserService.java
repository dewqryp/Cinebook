package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.user.UserChangePasswordRequest;
import org.dewqryp.cinebook.dto.request.user.UserRegisterRequest;
import org.dewqryp.cinebook.dto.request.user.UserUpdateRequest;
import org.dewqryp.cinebook.dto.response.user.UserResponse;
import org.dewqryp.cinebook.entity.User;
import org.dewqryp.cinebook.exception.EmailInUseException;
import org.dewqryp.cinebook.exception.IncorrectPasswordException;
import org.dewqryp.cinebook.exception.UserHasBookingsException;
import org.dewqryp.cinebook.exception.UserNotFoundException;
import org.dewqryp.cinebook.mapper.UserMapper;
import org.dewqryp.cinebook.repository.BookingRepository;
import org.dewqryp.cinebook.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse register(UserRegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailInUseException("Email already in use");
        }

        String encodedPassword = passwordEncoder.encode(request.password());

        UserRegisterRequest normalizedRequest = new UserRegisterRequest(
                normalizedEmail, request.password(), request.firstName(), request.secondName());
        User user = UserMapper.toUser(normalizedRequest, encodedPassword);
        User savedUser = userRepository.save(user);

        return UserMapper.toUserResponse(savedUser);
    }

    public UserResponse findByEmail(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return UserMapper.toUserResponse(user);
    }

    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return UserMapper.toUserResponse(user);
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(UserMapper::toUserResponse)
                .toList();
    }

    @Transactional
    public void deleteById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        if (bookingRepository.existsByUserId(id)) {
            throw new UserHasBookingsException("Cannot delete a user with booking history");
        }
        userRepository.delete(user);
    }

    @Transactional
    public UserResponse updateProfile(String principalEmail, String requestedEmail, UserUpdateRequest request) {
        String normalizedEmail = requireOwnEmail(principalEmail, requestedEmail);
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        UserMapper.updateUser(user, request);

        return UserMapper.toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse changePassword(String principalEmail, String requestedEmail, UserChangePasswordRequest request) {
        String normalizedEmail = requireOwnEmail(principalEmail, requestedEmail);
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new IncorrectPasswordException("Incorrect password");
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new IncorrectPasswordException(
                    "New password must differ from the current password"
            );
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));

        return UserMapper.toUserResponse(userRepository.save(user));
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(normalizeEmail(email));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String requireOwnEmail(String principalEmail, String requestedEmail) {
        String normalizedPrincipal = normalizeEmail(principalEmail);
        if (!normalizedPrincipal.equals(normalizeEmail(requestedEmail))) {
            throw new UserNotFoundException("User not found");
        }
        return normalizedPrincipal;
    }
}