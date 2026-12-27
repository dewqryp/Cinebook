package org.dewqryp.cinebook.service;

import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.entity.User;
import org.dewqryp.cinebook.exception.EmailInUseException;
import org.dewqryp.cinebook.exception.IncorrectPasswordException;
import org.dewqryp.cinebook.exception.UserNotFoundException;
import org.dewqryp.cinebook.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User register(String email, String rawPassword, String firstName, String secondName) {
        String normalizedEmail = email.toLowerCase().trim();
        if(userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailInUseException("Email already in use");
        }
        String encodedPassword = passwordEncoder.encode(rawPassword);
        User user = new User(normalizedEmail, encodedPassword, firstName, secondName);
        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase()).orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public void deleteById(Long id) {
        if(!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found");
        }
        userRepository.deleteById(id);
    }

    public User updateProfile(String email, String firstName, String secondName) {
        User user = findByEmail(email);
        if(firstName == null || secondName == null || firstName.isBlank() || secondName.isBlank()) {
            throw new IllegalArgumentException("First name and second name cannot be null or blank");
        }
        user.setFirstName(firstName);
        user.setSecondName(secondName);
        return userRepository.save(user);
    }

    public User changePassword(String email, String oldPassword, String newPassword) {
        User user = findByEmail(email);
        if(!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IncorrectPasswordException("Incorrect password");
        }

        if (newPassword.isBlank() || passwordEncoder.matches(newPassword, user.getPassword()) || newPassword.length() < 8) {
            throw new IncorrectPasswordException("New password cannot be blank or the same as the current password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(user);



    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }
}

