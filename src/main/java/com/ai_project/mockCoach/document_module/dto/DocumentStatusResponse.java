
package com.ai_project.mockCoach.document_module.dto;

import com.ai_project.mockCoach.document_module.enums.DocumentStatus;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class DocumentStatusResponse {

    private UUID documentId;

    private DocumentStatus status;

    private String processingError;

    private Instant updatedAt;
}
