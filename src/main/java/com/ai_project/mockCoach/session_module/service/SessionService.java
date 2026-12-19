
package com.ai_project.mockCoach.session_module.service;

import com.ai_project.mockCoach.auth_module.entity.UserEntity;
import com.ai_project.mockCoach.auth_module.repository.UserRepository;

import com.ai_project.mockCoach.session_module.dto.request.*;
import com.ai_project.mockCoach.session_module.dto.response.*;
import com.ai_project.mockCoach.session_module.entity.SessionEntity;
import com.ai_project.mockCoach.session_module.enums.SessionStatus;
import com.ai_project.mockCoach.session_module.mapper.SessionMapper;
import com.ai_project.mockCoach.session_module.repository.SessionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SessionService {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final SessionMapper sessionMapper;

    private UserEntity getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"
                ));
    }

    private SessionEntity getOwnedSession(
            UUID sessionId,
            Long userId
    ) {
        return sessionRepository
                .findByIdAndUserEntity_Id(sessionId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Session not found"
                ));
    }

    // CREATE SESSION
    public SessionResponse createSession(
            CreateSessionRequest request,
            Authentication authentication
    ) {
        UserEntity user = getCurrentUser(authentication);

        SessionEntity session = sessionMapper.toEntity(request);

        session.setUserEntity(user);
        session.setStatus(SessionStatus.CREATED);

        SessionEntity savedSession =
                sessionRepository.save(session);

        return sessionMapper.toResponse(savedSession);
    }

    // GET ALL SESSIONS
    @Transactional(readOnly = true)
    public SessionListResponse getAllSessions(
            Authentication authentication,
            int page,
            int size
    ) {
        UserEntity user = getCurrentUser(authentication);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<SessionEntity> result =
                sessionRepository.findAllByUserEntity_Id(
                        user.getId(),
                        pageable
                );

        return SessionListResponse.builder()
                .sessions(
                        result.getContent()
                                .stream()
                                .map(sessionMapper::toResponse)
                                .toList()
                )
                .currentPage(result.getNumber())
                .totalPages(result.getTotalPages())
                .totalElements(result.getTotalElements())
                .pageSize(result.getSize())
                .build();
    }

    // GET SESSION BY ID
    @Transactional(readOnly = true)
    public SessionResponse getSession(
            UUID sessionId,
            Authentication authentication
    ) {
        UserEntity user = getCurrentUser(authentication);

        SessionEntity session =
                getOwnedSession(sessionId, user.getId());

        return sessionMapper.toResponse(session);
    }

    // UPDATE SESSION
    public SessionResponse updateSession(
            UUID sessionId,
            UpdateSessionRequest request,
            Authentication authentication
    ) {
        UserEntity user = getCurrentUser(authentication);

        SessionEntity session =
                getOwnedSession(sessionId, user.getId());

        if (session.getStatus() != SessionStatus.CREATED
                && session.getStatus() != SessionStatus.READY) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Session cannot be updated in its current state"
            );
        }

        sessionMapper.updateEntity(request, session);

        return sessionMapper.toResponse(
                sessionRepository.save(session)
        );
    }

    // START SESSION
    public SessionResponse startSession(
            UUID sessionId,
            Authentication authentication
    ) {
        UserEntity user = getCurrentUser(authentication);

        SessionEntity session =
                getOwnedSession(sessionId, user.getId());

        if (session.getStatus() != SessionStatus.READY) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Session is not ready to start"
            );
        }

        session.setStatus(SessionStatus.ACTIVE);

        return sessionMapper.toResponse(
                sessionRepository.save(session)
        );
    }

    // CANCEL SESSION
    public SessionResponse cancelSession(
            UUID sessionId,
            Authentication authentication
    ) {
        UserEntity user = getCurrentUser(authentication);

        SessionEntity session =
                getOwnedSession(sessionId, user.getId());

        if (session.getStatus() == SessionStatus.COMPLETED
                || session.getStatus() == SessionStatus.EXPIRED
                || session.getStatus() == SessionStatus.FAILED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This session cannot be cancelled"
            );
        }

        session.setStatus(SessionStatus.EXPIRED);

        return sessionMapper.toResponse(
                sessionRepository.save(session)
        );
    }

    // DELETE SESSION
    public void deleteSession(
            UUID sessionId,
            Authentication authentication
    ) {
        UserEntity user = getCurrentUser(authentication);

        SessionEntity session =
                getOwnedSession(sessionId, user.getId());

        if (session.getStatus() == SessionStatus.ACTIVE
                || session.getStatus() == SessionStatus.EVALUATING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete an active interview"
            );
        }

        sessionRepository.delete(session);
    }

    // GET SESSION STATUS
    @Transactional(readOnly = true)
    public SessionStatus getSessionStatus(
            UUID sessionId,
            Authentication authentication
    ) {
        UserEntity user = getCurrentUser(authentication);

        SessionEntity session =
                getOwnedSession(sessionId, user.getId());

        return session.getStatus();
    }
}
