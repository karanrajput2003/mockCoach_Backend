package com.ai_project.mockCoach.auth_module.controller;

import com.ai_project.mockCoach.auth_module.dto.SignInDto;
import com.ai_project.mockCoach.auth_module.dto.SignInResponseDto;
import com.ai_project.mockCoach.auth_module.dto.SignUpDto;
import com.ai_project.mockCoach.auth_module.dto.UserDto;
import com.ai_project.mockCoach.auth_module.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/userSignup")
    public ResponseEntity<UserDto> userSignUp(@RequestBody SignUpDto signUpDto) {
        UserDto signupUser = authService.userSignup(signUpDto);

        return ResponseEntity.ok(signupUser);
    }

    @PostMapping("/userSignin")
    public ResponseEntity<SignInResponseDto> userSignin(@RequestBody SignInDto signInDto, HttpServletRequest request, HttpServletResponse response) {
        SignInResponseDto signInResponseDto = authService.userSignin(signInDto);

        Cookie cookie = new Cookie("refreshToken", signInResponseDto.getRefreshToken());
        cookie.setHttpOnly(true);
        response.addCookie(cookie);

        return ResponseEntity.ok(signInResponseDto);
    }

}
