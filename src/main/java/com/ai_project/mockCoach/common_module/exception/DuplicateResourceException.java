package com.ai_project.mockCoach.common_module.exception;

/** Thrown when creating something that already exists (e.g. signing up with a taken email). Maps to HTTP 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
