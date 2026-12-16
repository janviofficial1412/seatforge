package com.seatforge.backend.identity.controller;

import com.seatforge.backend.identity.dto.LoginRequest;
import com.seatforge.backend.identity.dto.LoginResponse;
import com.seatforge.backend.identity.dto.RefreshRequest;
import com.seatforge.backend.identity.service.AuthenticationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.seatforge.backend.identity.dto.RegisterRequest;
import com.seatforge.backend.identity.service.RegistrationService;

import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationService authenticationService;
    private final RegistrationService registrationService;

    public AuthController(
            AuthenticationService authenticationService,
            RegistrationService registrationService) {

        this.authenticationService = authenticationService;
        this.registrationService = registrationService;
    }

    // USER REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest request) {

        registrationService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authenticationService.login(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @Valid @RequestBody RefreshRequest request) {

        return ResponseEntity.ok(
                authenticationService.refresh(request)
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @Valid @RequestBody RefreshRequest request) {

        authenticationService.logout(request);

        return ResponseEntity.ok("Logout successful");
    }
}
