package com.ai_project.mockCoach.auth_module.service;

import com.ai_project.mockCoach.auth_module.dto.SignInDto;
import com.ai_project.mockCoach.auth_module.dto.SignUpDto;
import com.ai_project.mockCoach.auth_module.dto.UserDto;
import com.ai_project.mockCoach.auth_module.entity.UserEntity;
import com.ai_project.mockCoach.auth_module.mapper.UserMapper;
import com.ai_project.mockCoach.auth_module.repository.UserRepository;
import com.ai_project.mockCoach.common_module.exception.DuplicateResourceException;
import com.ai_project.mockCoach.common_module.exception.InvalidTokenException;
import com.ai_project.mockCoach.common_module.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final UserMapper userMapper;

    @Transactional
    public UserDto signUp(SignUpDto signUpDto) {
        String email = normalizeEmail(signUpDto.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User with email " + email + " already exists");
        }

        UserEntity user = userMapper.toEntity(signUpDto);
        // Never store the raw password - only the BCrypt hash.
        user.setPassword(passwordEncoder.encode(signUpDto.getPassword()));

        try {
            UserEntity savedUser = userRepository.save(user);

            // Convert Entity to Response DTO
            return userMapper.toDto(savedUser);
//            return toUserDto(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException e) {
            // Two simultaneous sign-ups with the same email: the DB unique constraint wins.
            throw new DuplicateResourceException("User with email " + email + " already exists");
        }
    }

    public AuthTokens signIn(SignInDto signInDto) {
        // Throws BadCredentialsException (-> 401) when the email or password is wrong.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        normalizeEmail(signInDto.getEmail()), signInDto.getPassword()));

        UserEntity user = (UserEntity) authentication.getPrincipal();
        return issueTokens(user);
    }

    public AuthTokens refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidTokenException("Refresh token is missing");
        }
        Long userId = jwtService.getUserIdFromRefreshToken(refreshToken);
        UserEntity user = userDetailsService.loadUserById(userId);
        return issueTokens(user);
    }

    public UserDto toUserDto(UserEntity user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        return dto;
    }

    private AuthTokens issueTokens(UserEntity user) {
        return new AuthTokens(
                user.getId(),
                jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
