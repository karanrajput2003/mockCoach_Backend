package com.ai_project.mockCoach.session_module.dto.request;

import com.ai_project.mockCoach.session_module.enums.Difficulty;
import com.ai_project.mockCoach.session_module.enums.InterviewType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSessionRequest {

    @Size(max = 150)
    private String role;

    private InterviewType interviewType;

    private Difficulty difficulty;

    @Min(value = 1)
    @Max(value = 50)
    private Integer totalQuestions;
}

