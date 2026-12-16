package com.seatforge.backend.identity.service;

import com.seatforge.backend.identity.dto.RefreshTokenRotationResult;
import com.seatforge.backend.identity.entity.RefreshToken;
import com.seatforge.backend.identity.entity.User;
import com.seatforge.backend.identity.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final long REFRESH_TOKEN_EXPIRY_DAYS = 7;

    private final RefreshTokenRepository refreshTokenRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public String createRefreshToken(User user) {

        String rawToken = generateRawToken();

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setFamilyId(UUID.randomUUID());
        refreshToken.setExpiresAt(
                OffsetDateTime.now().plusDays(REFRESH_TOKEN_EXPIRY_DAYS)
        );

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to hash refresh token", exception
            );
        }
    }

    @Transactional
    public RefreshTokenRotationResult rotateRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid refresh token"));

        // Reuse detection
        if (oldToken.getRevokedAt() != null) {

            revokeTokenFamily(oldToken.getFamilyId());

            throw new IllegalArgumentException(
                    "Refresh token reuse detected. Login again."
            );
        }

        if (oldToken.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new IllegalArgumentException("Refresh token expired");
        }

        String newRawToken = generateRawToken();

        RefreshToken newToken = new RefreshToken();
        newToken.setUser(oldToken.getUser());
        newToken.setFamilyId(oldToken.getFamilyId());
        newToken.setTokenHash(hashToken(newRawToken));
        newToken.setExpiresAt(
                OffsetDateTime.now().plusDays(REFRESH_TOKEN_EXPIRY_DAYS)
        );

        RefreshToken savedNewToken = refreshTokenRepository.save(newToken);

        oldToken.setRevokedAt(OffsetDateTime.now());
        oldToken.setReplacedBy(savedNewToken);

        Long userId = oldToken.getUser().getId();
        String email = oldToken.getUser().getEmail();

        refreshTokenRepository.save(oldToken);

        return new RefreshTokenRotationResult(newRawToken, userId, email);
    }

    private void revokeTokenFamily(UUID familyId) {
        refreshTokenRepository.revokeActiveTokensByFamilyId(familyId);
    }

    private String generateRawToken() {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    @Transactional
    public void revokeRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository.findByTokenHashForUpdate(tokenHash)
                .ifPresent(token -> {
                    if (token.getRevokedAt() == null) {
                        token.setRevokedAt(OffsetDateTime.now());
                        refreshTokenRepository.save(token);
                    }
                });
    }
}
