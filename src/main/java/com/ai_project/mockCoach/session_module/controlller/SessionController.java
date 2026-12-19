package com.ai_project.mockCoach.session_module.controlller;

import com.ai_project.mockCoach.auth_module.dto.UserDto;
import com.ai_project.mockCoach.auth_module.entity.UserEntity;
import com.ai_project.mockCoach.common_module.advice.ApiResponse;
import com.ai_project.mockCoach.interview_module.service.InterviewService;
import com.ai_project.mockCoach.session_module.dto.request.CreateSessionRequest;
import com.ai_project.mockCoach.session_module.dto.response.SessionResponse;
import com.ai_project.mockCoach.session_module.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sesssion")
@AllArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @Operation(summary = "Create a new session", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<SessionResponse>> createSession(@Valid @RequestBody CreateSessionRequest createSessionRequest, @AuthenticationPrincipal UserEntity user) {
        SessionResponse createdSession = sessionService.createSession(createSessionRequest,user);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(createdSession));
    }

}
