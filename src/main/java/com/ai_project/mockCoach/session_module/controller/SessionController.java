package com.ai_project.mockCoach.session_module.controller;

import com.ai_project.mockCoach.session_module.dto.request.*;
import com.ai_project.mockCoach.session_module.dto.response.*;
import com.ai_project.mockCoach.session_module.enums.SessionStatus;
import com.ai_project.mockCoach.session_module.service.SessionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
@Tag(
        name = "Session Management",
        description = "APIs for creating and managing AI mock interview sessions"
)
@SecurityRequirement(name = "bearerAuth")
public class SessionController {

    private final SessionService sessionService;

    // CREATE SESSION
    @PostMapping
    @Operation(
            summary = "Create interview session",
            description = "Creates a new interview session for the authenticated user"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Session created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<SessionResponse> createSession(
            @Valid @RequestBody CreateSessionRequest request,
            Authentication authentication
    ) {
        SessionResponse response =
                sessionService.createSession(request, authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL SESSIONS
    @GetMapping
    @Operation(
            summary = "Get all sessions",
            description = "Returns paginated sessions belonging to the authenticated user"
    )
    public ResponseEntity<SessionListResponse> getAllSessions(
            Authentication authentication,
            @Parameter(description = "Page number, starting from 0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of records per page")
            @RequestParam(defaultValue = "10") int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        return ResponseEntity.ok(
                sessionService.getAllSessions(authentication, page, size)
        );
    }

    // GET SESSION BY ID
    @GetMapping("/{sessionId}")
    @Operation(
            summary = "Get session by ID",
            description = "Fetches a specific session belonging to the authenticated user"
    )
    public ResponseEntity<SessionResponse> getSession(
            @Parameter(description = "Session UUID")
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                sessionService.getSession(sessionId, authentication)
        );
    }

    // UPDATE SESSION
    @PatchMapping("/{sessionId}")
    @Operation(
            summary = "Update session",
            description = "Updates session configuration before the interview starts"
    )
    public ResponseEntity<SessionResponse> updateSession(
            @PathVariable UUID sessionId,
            @Valid @RequestBody UpdateSessionRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                sessionService.updateSession(
                        sessionId,
                        request,
                        authentication
                )
        );
    }

    // START SESSION
    @PostMapping("/{sessionId}/start")
    @Operation(
            summary = "Start interview session",
            description = "Starts the interview for the selected session"
    )
    public ResponseEntity<SessionResponse> startSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                sessionService.startSession(sessionId, authentication)
        );
    }

    // CANCEL SESSION
    @PostMapping("/{sessionId}/cancel")
    @Operation(
            summary = "Cancel interview session",
            description = "Cancels an interview session"
    )
    public ResponseEntity<SessionResponse> cancelSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                sessionService.cancelSession(sessionId, authentication)
        );
    }

    // DELETE SESSION
    @DeleteMapping("/{sessionId}")
    @Operation(
            summary = "Delete session",
            description = "Deletes a session belonging to the authenticated user"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Session deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Session not found")
    })
    public ResponseEntity<Void> deleteSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        sessionService.deleteSession(sessionId, authentication);

        return ResponseEntity.noContent().build();
    }

    // GET SESSION STATUS
    @GetMapping("/{sessionId}/status")
    @Operation(
            summary = "Get session status",
            description = "Returns the current lifecycle status of an interview session"
    )
    public ResponseEntity<SessionStatus> getSessionStatus(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                sessionService.getSessionStatus(sessionId, authentication)
        );
    }
}

