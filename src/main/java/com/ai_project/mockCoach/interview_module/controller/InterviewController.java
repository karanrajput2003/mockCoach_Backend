package com.ai_project.mockCoach.interview_module.controller;

import com.ai_project.mockCoach.interview_module.service.InterviewService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/interview")
@AllArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

}
