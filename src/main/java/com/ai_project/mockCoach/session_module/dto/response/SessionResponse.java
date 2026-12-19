package com.ai_project.mockCoach.session_module.dto.response;

import com.ai_project.mockCoach.session_module.enums.Difficulty;
import com.ai_project.mockCoach.session_module.enums.InterviewType;
import com.ai_project.mockCoach.session_module.enums.SessionStatus;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class SessionResponse {

    private UUID id;

    private String role;

    private InterviewType interviewType;

    private Difficulty difficulty;

    private Integer totalQuestions;

    private SessionStatus status;

    private String planVersion;

    private Instant createdAt;

    private Instant updatedAt;
}
