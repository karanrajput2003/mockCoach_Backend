package com.ai_project.mockCoach.auth_module.controller;

import com.ai_project.mockCoach.auth_module.dto.SignInDto;
import com.ai_project.mockCoach.auth_module.dto.SignInResponseDto;
import com.ai_project.mockCoach.auth_module.dto.SignUpDto;
import com.ai_project.mockCoach.auth_module.dto.UserDto;
import com.ai_project.mockCoach.auth_module.entities.UserEntity;
import com.ai_project.mockCoach.auth_module.service.AuthService;
import com.ai_project.mockCoach.auth_module.service.AuthTokens;
import com.ai_project.mockCoach.common_module.advice.ApiResponse;
import com.ai_project.mockCoach.common_module.config.JwtProperties;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.Duration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Sign up, sign in, token refresh and current user")
public class AuthController {

    private static final String REFRESH_COOKIE = "refreshToken";
    private static final String REFRESH_COOKIE_PATH = "/api/v1/auth";

    private final AuthService authService;
    private final JwtProperties jwtProperties;

    @Value("${app.cookie.secure:true}")
    private boolean cookieSecure;

    @Value("${app.cookie.same-site:Lax}")
    private String cookieSameSite;

    @Operation(summary = "Create a new account")
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<UserDto>> signUp(@Valid @RequestBody SignUpDto signUpDto) {
        UserDto createdUser = authService.signUp(signUpDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(createdUser));
    }

    @Operation(summary = "Sign in",
            description = "Returns the access token in the body and sets the refresh token as an HttpOnly cookie.")
    @PostMapping("/signin")
    public ResponseEntity<ApiResponse<SignInResponseDto>> signIn(@Valid @RequestBody SignInDto signInDto) {
        return tokenResponse(authService.signIn(signInDto));
    }

    /** Issues a new access token (and rotates the refresh token) using the HttpOnly refresh cookie. */
    @Operation(summary = "Get a new access token using the refresh cookie")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<SignInResponseDto>> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        return tokenResponse(authService.refresh(refreshToken));
    }

    @Operation(summary = "Clear the refresh cookie")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO).toString())
                .build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword() {
        return ResponseEntity.ok("Password Changes Successfully");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword() {
        return ResponseEntity.ok("Reset Password Successfully");
    }

    /** Protected endpoint - handy to verify that a token works. */
    @Operation(summary = "Get the signed-in user", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> me(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(ApiResponse.success(authService.toUserDto(user)));
    }

    private ResponseEntity<ApiResponse<SignInResponseDto>> tokenResponse(AuthTokens tokens) {
        ResponseCookie cookie = refreshCookie(tokens.refreshToken(), jwtProperties.refreshTokenExpiration());
        SignInResponseDto body = new SignInResponseDto(tokens.userId(), tokens.accessToken());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(body));
    }

    private ResponseCookie refreshCookie(String value, Duration maxAge) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)            // JavaScript cannot read it -> XSS cannot steal it
                .secure(cookieSecure)      // HTTPS only (true by default)
                .sameSite(cookieSameSite)
                .path(REFRESH_COOKIE_PATH)
                .maxAge(maxAge)
                .build();
    }
}
