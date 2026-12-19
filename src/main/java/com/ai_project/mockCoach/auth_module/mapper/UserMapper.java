package com.ai_project.mockCoach.auth_module.mapper;

import com.ai_project.mockCoach.auth_module.dto.SignUpDto;
import com.ai_project.mockCoach.auth_module.dto.UserDto;
import com.ai_project.mockCoach.auth_module.entity.UserEntity;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // Request DTO -> Entity
    UserEntity toEntity(SignUpDto signUpDto);

    // Entity -> Response DTO
    UserDto toDto(UserEntity userEntity);
}