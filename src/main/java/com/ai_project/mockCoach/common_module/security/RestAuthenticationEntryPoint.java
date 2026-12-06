package com.ai_project.mockCoach.common_module.security;

import com.ai_project.mockCoach.common_module.filters.JwtAuthFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Called by Spring Security when an unauthenticated request hits a protected route.
 * Without this, Spring answers with an empty 403. We forward to GlobalExceptionHandler so the
 * client receives a proper 401 in our standard JSON format.
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final HandlerExceptionResolver resolver;

    public RestAuthenticationEntryPoint(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) {
        // Prefer the specific reason recorded by JwtAuthFilter (e.g. "Token expired").
        Object reason = request.getAttribute(JwtAuthFilter.AUTH_ERROR_ATTRIBUTE);
        AuthenticationException exception =
                reason instanceof AuthenticationException ae ? ae : authException;
        resolver.resolveException(request, response, null, exception);
    }
}
