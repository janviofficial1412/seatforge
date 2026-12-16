package com.seatforge.backend.identity.service;

import com.seatforge.backend.identity.dto.LoginRequest;
import com.seatforge.backend.identity.dto.LoginResponse;
import com.seatforge.backend.identity.dto.RefreshRequest;
import com.seatforge.backend.identity.dto.RefreshTokenRotationResult;
import com.seatforge.backend.identity.entity.User;
import com.seatforge.backend.identity.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthenticationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        String normalizedEmail =
                request.getEmail().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPasswordHash())) {

            throw new IllegalArgumentException("Invalid email or password");
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new IllegalStateException("Account is not active");
        }

        String accessToken = jwtService.generateToken(
                user.getId(),
                user.getEmail()
        );
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new LoginResponse(
                accessToken,
                refreshToken,
                user.getId(),
                user.getEmail()
        );
    }

    public LoginResponse refresh(RefreshRequest request) {

        RefreshTokenRotationResult result =
                refreshTokenService.rotateRefreshToken(
                        request.getRefreshToken()
                );

        String accessToken = jwtService.generateToken(
                result.userId(),
                result.email()
        );

        return new LoginResponse(
                accessToken,
                result.refreshToken(),
                result.userId(),
                result.email()
        );
    }

    public void logout(RefreshRequest request) {
        refreshTokenService.revokeRefreshToken(
                request.getRefreshToken()
        );
    }
}
