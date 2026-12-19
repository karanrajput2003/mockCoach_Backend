package com.ai_project.mockCoach.session_module.repository;

import com.ai_project.mockCoach.session_module.entity.SessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository

public interface SessionRepository extends JpaRepository<SessionEntity, UUID> {
}
