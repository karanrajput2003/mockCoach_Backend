package com.ai_project.mockCoach.auth_module.service;

import com.ai_project.mockCoach.auth_module.entities.UserEntity;
import com.ai_project.mockCoach.auth_module.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Tells Spring Security how to load users. Spring's DaoAuthenticationProvider picks this bean up
 * automatically and uses it together with the PasswordEncoder bean to verify email + password.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /** Called by Spring Security during sign-in. The "username" is the user's email. */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    /** Called by the JWT filter on every authenticated request (the token subject is the user id). */
    public UserEntity loadUserById(Long id) throws UsernameNotFoundException {
        return userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
