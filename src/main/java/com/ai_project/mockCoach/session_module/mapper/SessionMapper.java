package com.ai_project.mockCoach.session_module.mapper;

import com.ai_project.mockCoach.session_module.dto.request.CreateSessionRequest;
import com.ai_project.mockCoach.session_module.dto.request.UpdateSessionRequest;
import com.ai_project.mockCoach.session_module.dto.response.SessionResponse;
import com.ai_project.mockCoach.session_module.entity.SessionEntity;
import com.ai_project.mockCoach.auth_module.entity.UserEntity;
import com.ai_project.mockCoach.session_module.enums.SessionStatus;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.BeanMapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface SessionMapper {

    // Create Session
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userEntity", source = "user")
    @Mapping(target = "role", source = "request.role")
    @Mapping(target = "interviewType", source = "request.interviewType")
    @Mapping(target = "difficulty", source = "request.difficulty")
    @Mapping(target = "totalQuestions", source = "request.totalQuestions")
    @Mapping(target = "status", expression = "java(com.ai_project.mockCoach.session_module.enums.SessionStatus.CREATED)")
    @Mapping(target = "planVersion", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    SessionEntity toEntity(CreateSessionRequest request, UserEntity user);


    // Update Session
    @BeanMapping(
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userEntity", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "planVersion", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            UpdateSessionRequest request,
            @MappingTarget SessionEntity session
    );


    // Convert Entity to Response
    @Mapping(target = "id", source = "id")
    @Mapping(target = "role", source = "role")
    @Mapping(target = "interviewType", source = "interviewType")
    @Mapping(target = "difficulty", source = "difficulty")
    @Mapping(target = "totalQuestions", source = "totalQuestions")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "planVersion", source = "planVersion")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    SessionResponse toResponse(SessionEntity session);
}