package com.ai_project.mockCoach.common_module.service;

import com.ai_project.mockCoach.auth_module.entities.UserEntity;
import com.ai_project.mockCoach.common_module.config.JwtProperties;
import com.ai_project.mockCoach.common_module.exception.InvalidTokenException;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Plain unit test - needs no Spring context and no database. */
class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-unit-test-secret-1234567890";

    private JwtService serviceWith(Duration accessTtl, Duration refreshTtl) {
        return new JwtService(new JwtProperties(SECRET, accessTtl, refreshTtl));
    }

    private UserEntity user() {
        UserEntity user = new UserEntity();
        user.setId(42L);
        user.setEmail("user@example.com");
        user.setName("Test User");
        return user;
    }

    @Test
    void accessTokenRoundTrip() {
        JwtService service = serviceWith(Duration.ofMinutes(15), Duration.ofDays(30));
        String token = service.generateAccessToken(user());
        assertEquals(42L, service.getUserIdFromAccessToken(token));
    }

    @Test
    void refreshTokenRoundTrip() {
        JwtService service = serviceWith(Duration.ofMinutes(15), Duration.ofDays(30));
        String token = service.generateRefreshToken(user());
        assertEquals(42L, service.getUserIdFromRefreshToken(token));
    }

    @Test
    void refreshTokenCannotBeUsedAsAccessToken() {
        JwtService service = serviceWith(Duration.ofMinutes(15), Duration.ofDays(30));
        String refreshToken = service.generateRefreshToken(user());
        assertThrows(InvalidTokenException.class, () -> service.getUserIdFromAccessToken(refreshToken));
    }

    @Test
    void accessTokenCannotBeUsedAsRefreshToken() {
        JwtService service = serviceWith(Duration.ofMinutes(15), Duration.ofDays(30));
        String accessToken = service.generateAccessToken(user());
        assertThrows(InvalidTokenException.class, () -> service.getUserIdFromRefreshToken(accessToken));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService service = serviceWith(Duration.ofMinutes(-1), Duration.ofDays(30));
        String token = service.generateAccessToken(user());
        assertThrows(InvalidTokenException.class, () -> service.getUserIdFromAccessToken(token));
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtService service = serviceWith(Duration.ofMinutes(15), Duration.ofDays(30));
        String token = service.generateAccessToken(user());
        String tampered = token.substring(0, token.length() - 4) + "AAAA";
        assertThrows(InvalidTokenException.class, () -> service.getUserIdFromAccessToken(tampered));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        JwtService other = new JwtService(new JwtProperties(
                "a-completely-different-secret-key-0987654321", Duration.ofMinutes(15), Duration.ofDays(30)));
        JwtService service = serviceWith(Duration.ofMinutes(15), Duration.ofDays(30));
        String foreignToken = other.generateAccessToken(user());
        assertThrows(InvalidTokenException.class, () -> service.getUserIdFromAccessToken(foreignToken));
    }

    @Test
    void shortSecretFailsFast() {
        assertThrows(IllegalStateException.class, () ->
                new JwtService(new JwtProperties("too-short", Duration.ofMinutes(15), Duration.ofDays(30))));
    }
}
