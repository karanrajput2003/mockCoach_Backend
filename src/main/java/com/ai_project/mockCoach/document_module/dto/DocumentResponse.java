
package com.ai_project.mockCoach.document_module.dto;

import com.ai_project.mockCoach.document_module.enums.DocumentStatus;
import com.ai_project.mockCoach.document_module.enums.DocumentType;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class DocumentResponse {

    private UUID id;

    private UUID sessionId;

    private DocumentType documentType;

    private String originalFileName;

    private String contentType;

    private Long fileSize;

    private DocumentStatus status;

    private String processingError;

    private Instant createdAt;

    private Instant updatedAt;
}
