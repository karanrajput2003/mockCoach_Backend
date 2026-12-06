package com.ai_project.mockCoach.auth_module.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignInResponseDto {

    private Long u_id;
    private String accessToken;
    private String refreshToken;
}
