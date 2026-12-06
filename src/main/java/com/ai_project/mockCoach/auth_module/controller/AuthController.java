package com.ai_project.mockCoach.auth_module.controller;

import com.ai_project.mockCoach.auth_module.dto.SignUpDto;
import com.ai_project.mockCoach.auth_module.dto.UserDto;
import com.ai_project.mockCoach.auth_module.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/vi")
public class AuthController {

    private final AuthService authService;

    @GetMapping
    public String ret() {
        return "Hr;llo";
    }

    @PostMapping("/userSignup")
    public ResponseEntity<UserDto> userSignUp(@RequestBody SignUpDto signUpDto) {
        UserDto signupUser = authService.userSignup(signUpDto);

        return ResponseEntity.ok(signupUser);
    }
}
