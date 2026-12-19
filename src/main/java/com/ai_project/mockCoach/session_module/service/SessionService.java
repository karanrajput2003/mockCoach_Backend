package com.ai_project.mockCoach.session_module.service;

import com.ai_project.mockCoach.auth_module.entity.UserEntity;
import com.ai_project.mockCoach.session_module.dto.request.CreateSessionRequest;
import com.ai_project.mockCoach.session_module.dto.response.SessionResponse;
import com.ai_project.mockCoach.session_module.entity.SessionEntity;
import com.ai_project.mockCoach.session_module.mapper.SessionMapper;
import com.ai_project.mockCoach.session_module.repository.SessionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final SessionMapper sessionMapper;

    public SessionResponse createSession(CreateSessionRequest createSessionRequest, UserEntity user) {
        SessionEntity session = sessionMapper.toEntity(createSessionRequest, user);

        return sessionMapper.toResponse(sessionRepository.save(session));
    }
}
