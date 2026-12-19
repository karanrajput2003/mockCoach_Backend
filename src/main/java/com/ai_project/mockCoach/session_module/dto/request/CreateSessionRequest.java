package com.ai_project.mockCoach.session_module.dto.request;

import com.ai_project.mockCoach.session_module.enums.Difficulty;
import com.ai_project.mockCoach.session_module.enums.InterviewType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSessionRequest {

    @NotBlank(message = "Role is required")
    @Size(max = 150, message = "Role cannot exceed 150 characters")
    private String role;

    @NotNull(message = "Interview type is required")
    private InterviewType interviewType;

    @NotNull(message = "Difficulty is required")
    private Difficulty difficulty;

    @NotNull(message = "Total questions is required")
    @Min(value = 1, message = "At least 1 question is required")
    @Max(value = 50, message = "Maximum 50 questions allowed")
    private Integer totalQuestions;
}