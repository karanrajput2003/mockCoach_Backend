package com.ai_project.mockCoach.auth_module.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Body returned by sign-in and token refresh. The refresh token is NOT part of the body:
 * it is delivered only as an HttpOnly cookie so JavaScript can never read it.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignInResponseDto {

    private Long id;
    private String accessToken;
}
