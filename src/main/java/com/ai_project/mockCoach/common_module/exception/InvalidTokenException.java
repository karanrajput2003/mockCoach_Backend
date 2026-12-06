package com.ai_project.mockCoach.common_module.exception;

import org.springframework.security.core.AuthenticationException;

/** Thrown when a JWT is missing, malformed, expired, tampered with, or of the wrong type. Maps to HTTP 401. */
public class InvalidTokenException extends AuthenticationException {

    public InvalidTokenException(String message) {
        super(message);
    }

    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}
