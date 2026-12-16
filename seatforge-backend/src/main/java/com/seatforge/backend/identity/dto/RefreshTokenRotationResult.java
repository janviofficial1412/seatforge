package com.seatforge.backend.identity.dto;

public record RefreshTokenRotationResult(
        String refreshToken,
        Long userId,
        String email
) {
}
