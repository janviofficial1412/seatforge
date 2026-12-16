package com.seatforge.backend.identity.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expiration;
    private final String issuer;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expiration,
            @Value("${app.jwt.issuer}") String issuer) {

        this.secretKey = Keys.hmacShaKeyFor(
                Base64.getDecoder().decode(secret)
        );

        this.expiration = expiration;
        this.issuer = issuer;
    }

    public String generateToken(Long userId, String email) {

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    // Extract all claims after validating the token signature.
    public Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Extract user ID.
    public Long extractUserId(String token) {

        return Long.parseLong(
                extractAllClaims(token).getSubject()
        );
    }

    // Extract email.
    public String extractEmail(String token) {

        return extractAllClaims(token).get("email", String.class);
    }

    // Check whether the token has expired.
    public boolean isTokenValid(String token) {

        try {
            extractAllClaims(token);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }
}
