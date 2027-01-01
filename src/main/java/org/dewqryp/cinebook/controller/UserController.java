package org.dewqryp.cinebook.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.dewqryp.cinebook.dto.request.user.UserChangePasswordRequest;
import org.dewqryp.cinebook.dto.request.user.UserRegisterRequest;
import org.dewqryp.cinebook.dto.request.user.UserUpdateRequest;
import org.dewqryp.cinebook.dto.response.user.UserResponse;
import org.dewqryp.cinebook.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody @Valid UserRegisterRequest userRegisterRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(userRegisterRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    @PutMapping("/profile/{email}")
    public ResponseEntity<UserResponse> updateUserProfile(
            @PathVariable String email,
            Principal principal,
            @RequestBody @Valid UserUpdateRequest userUpdateRequest) {
        return ResponseEntity.ok(userService.updateProfile(principal.getName(), email, userUpdateRequest));
    }

    @PatchMapping("/password/{email}")
    public ResponseEntity<UserResponse> updateUserPassword(
            @PathVariable String email,
            Principal principal,
            @RequestBody @Valid UserChangePasswordRequest userChangePasswordRequest) {
        return ResponseEntity.ok(userService.changePassword(principal.getName(), email, userChangePasswordRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable @Positive Long id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
