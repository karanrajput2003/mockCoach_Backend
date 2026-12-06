package com.ai_project.mockCoach.auth_module.service;

/** Internal result of a successful sign-in / refresh. Not exposed directly over HTTP. */
public record AuthTokens(Long userId, String accessToken, String refreshToken) {
}
