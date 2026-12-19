package com.ai_project.mockCoach.auth_module.controller;

import com.ai_project.mockCoach.auth_module.dto.UserDto;
import com.ai_project.mockCoach.auth_module.entity.UserEntity;
import com.ai_project.mockCoach.auth_module.mapper.UserMapper;
import com.ai_project.mockCoach.common_module.advice.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
@Tag(name = "User", description = "Current user Info")
public class UserController {

    private final UserMapper userMapper;

    @Operation(summary = "Get the signed-in user", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> me(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(ApiResponse.success(userMapper.toDto(user)));
    }
}
