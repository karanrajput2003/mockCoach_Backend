
package com.ai_project.mockCoach.session_module.repository;

import com.ai_project.mockCoach.session_module.entity.SessionEntity;
import com.ai_project.mockCoach.session_module.enums.SessionStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SessionRepository
        extends JpaRepository<SessionEntity, UUID> {

    Page<SessionEntity> findAllByUserEntity_Id(
            Long userId,
            Pageable pageable
    );

    Optional<SessionEntity> findByIdAndUserEntity_Id(
            UUID sessionId,
            Long userId
    );

    boolean existsByIdAndUserEntity_Id(
            UUID sessionId,
            Long userId
    );

    long countByUserEntity_IdAndStatus(
            Long userId,
            SessionStatus status
    );

    Optional<SessionEntity> findByIdAndUserEntity_Email(
            UUID sessionId,
            String email
    );
}
