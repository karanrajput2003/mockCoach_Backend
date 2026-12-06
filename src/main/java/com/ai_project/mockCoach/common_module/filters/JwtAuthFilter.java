package com.ai_project.mockCoach.common_module.filters;

import com.ai_project.mockCoach.auth_module.entities.UserEntity;
import com.ai_project.mockCoach.auth_module.service.CustomUserDetailsService;
import com.ai_project.mockCoach.common_module.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Reads "Authorization: Bearer <access token>", validates it and puts the user into the
 * SecurityContext. It deliberately does NOT reject requests itself: if the token is bad we just
 * leave the request unauthenticated and remember why. Spring Security's authorization rules then
 * decide - public routes still work, protected routes get a clean 401 from RestAuthenticationEntryPoint.
 *
 * This class is intentionally NOT a @Component. It is created once in SecurityConfig, so it is only
 * registered inside the security filter chain and cannot accidentally run twice.
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    /** Request attribute holding the AuthenticationException that explains why the token was rejected. */
    public static final String AUTH_ERROR_ATTRIBUTE = "mockcoach.auth.error";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header != null
                && header.startsWith(BEARER_PREFIX)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(BEARER_PREFIX.length()).trim();
            try {
                Long userId = jwtService.getUserIdFromAccessToken(token);
                UserEntity user = userDetailsService.loadUserById(userId);

                UsernamePasswordAuthenticationToken authentication =
                        UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (AuthenticationException e) {
                log.debug("JWT authentication failed: {}", e.getMessage());
                SecurityContextHolder.clearContext();
                request.setAttribute(AUTH_ERROR_ATTRIBUTE, e);
            }
        }

        filterChain.doFilter(request, response);
    }
}
