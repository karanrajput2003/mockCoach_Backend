package com.ai_project.mockCoach.auth_module.service;

import com.ai_project.mockCoach.auth_module.dto.SignUpDto;
import com.ai_project.mockCoach.auth_module.dto.UserDto;
import com.ai_project.mockCoach.auth_module.entities.UserEntity;
import com.ai_project.mockCoach.auth_module.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public UserDto userSignup(SignUpDto signUpDto) {
        Optional<UserEntity> user = userRepository.findByEmail(signUpDto);
        if(user.isPresent()) {
            throw new RuntimeException("User with email: " + signUpDto.getEmail() + " already exists");
        }
        UserEntity toBeCreatedUser = modelMapper.map(signUpDto, UserEntity.class);
        UserEntity savedUser = userRepository.save(toBeCreatedUser);
        return modelMapper.map(savedUser,UserDto.class);
    }
}
