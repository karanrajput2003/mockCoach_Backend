package com.ai_project.mockCoach.auth_module.repository;

import com.ai_project.mockCoach.auth_module.dto.SignUpDto;
import com.ai_project.mockCoach.auth_module.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmail(SignUpDto signUpDto);
}
