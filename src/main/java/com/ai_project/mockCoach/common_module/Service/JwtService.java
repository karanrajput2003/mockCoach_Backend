package com.ai_project.mockCoach.common_module.service;

import com.ai_project.mockCoach.auth_module.entities.UserEntity;
import com.ai_project.mockCoach.common_module.config.JwtProperties;
import com.ai_project.mockCoach.common_module.exception.InvalidTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

@Service
public class JwtService {

    private static final String TOKEN_TYPE_CLAIM = "type";
    private static final String ACCESS_TOKEN = "access";
    private static final String REFRESH_TOKEN = "refresh";

    private final JwtProperties properties;
    private final SecretKey secretKey;
    private final JwtParser parser;

    public JwtService(JwtProperties properties) {
        this.properties = properties;

        // Fail fast at startup instead of failing on the first login.
        if (properties.secret() == null
                || properties.secret().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("jwt.secret (JWT_SECRET) must be set and at least 32 bytes long");
        }
        this.secretKey = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.parser = Jwts.parser().verifyWith(secretKey).build();
    }

    public String generateAccessToken(UserEntity user) {
        return buildToken(user, ACCESS_TOKEN, properties.accessTokenExpiration());
    }

    public String generateRefreshToken(UserEntity user) {
        return buildToken(user, REFRESH_TOKEN, properties.refreshTokenExpiration());
    }

    public Long getUserIdFromAccessToken(String token) {
        return parseUserId(token, ACCESS_TOKEN);
    }

    public Long getUserIdFromRefreshToken(String token) {
        return parseUserId(token, REFRESH_TOKEN);
    }

    private String buildToken(UserEntity user, String type, Duration timeToLive) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim(TOKEN_TYPE_CLAIM, type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + timeToLive.toMillis()))
                .signWith(secretKey)
                .compact();
    }

    /**
     * Verifies signature + expiry and checks the token is of the expected type, so a refresh token
     * can never be used as an access token (and vice versa).
     */
    private Long parseUserId(String token, String expectedType) {
        try {
            Claims claims = parser.parseSignedClaims(token).getPayload();
            if (!expectedType.equals(claims.get(TOKEN_TYPE_CLAIM, String.class))) {
                throw new InvalidTokenException("Invalid token type");
            }
            return Long.valueOf(claims.getSubject());
        } catch (ExpiredJwtException e) {
            throw new InvalidTokenException("Token expired", e);
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid token", e);
        }
    }
}
