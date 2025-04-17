package com.rezi.rest.api;

import com.rezi.rest.models.auth.ChangePasswordRequest;
import com.rezi.rest.models.auth.LoginRequest;
import com.rezi.rest.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(
        name = "Authentication Endpoints",
        description = "Handles user access and password operations"
)
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    @Operation(
            summary = "User login",
            description = "Processes user login with provided credentials"
    )
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
        log.info("User login attempt: {}", request.getUsername());

        boolean authenticated = !userService.isInvalidPassword(
                request.getUsername(),
                request.getPassword()
        );

        if (!authenticated) {
            log.warn("Authentication failed for: {}", request.getUsername());
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password"));
        }

        log.info("User authenticated: {}", request.getUsername());
        return ResponseEntity.ok(Map.of("message", "Login successful"));
    }

    @PutMapping("/change-password")
    @Operation(
            summary = "Update user password",
            description = "Enables users to modify their current password"
    )
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        log.info("Request to change password for user: {}", request.getUsername());

        try {
            userService.updatePassword(
                    request.getUsername(),
                    request.getOldPassword(),
                    request.getNewPassword()
            );

            log.info("Password update successful for: {}", request.getUsername());
            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));

        } catch (IllegalArgumentException ex) {
            log.warn("Password update error for {}: {}", request.getUsername(), ex.getMessage());
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }
}
