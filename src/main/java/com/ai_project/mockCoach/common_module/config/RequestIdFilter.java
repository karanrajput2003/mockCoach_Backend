package com.ai_project.mockCoach.common_module.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.extern.slf4j.Slf4j;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    private static final String REQUEST_ID = "requestId";
    private static final String HEADER_NAME = "X-Request-ID";

    private static final Pattern VALID_ID =
            Pattern.compile("^[a-zA-Z0-9-]{1,64}$");

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String requestId = request.getHeader(HEADER_NAME);

        // Accept a valid upstream ID or generate a new one.
        if (requestId == null || !VALID_ID.matcher(requestId).matches()) {
            requestId = UUID.randomUUID().toString();
        }

        long startTime = System.currentTimeMillis();

        MDC.put(REQUEST_ID, requestId);

        // Return the same ID to the client.
        response.setHeader(HEADER_NAME, requestId);

        try {
            log.info("Incoming request: {} {}",
                    request.getMethod(), request.getRequestURI());

            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            log.error("Request failed: {} {}",
                    request.getMethod(),
                    request.getRequestURI(),
                    ex);
            throw ex;

        } finally {
            long duration = System.currentTimeMillis() - startTime;

            log.info("Completed request: {} {} | Status: {} | Duration: {} ms",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    duration);

            MDC.remove(REQUEST_ID);
        }
    }
}
