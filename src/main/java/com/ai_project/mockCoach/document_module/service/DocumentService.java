
package com.ai_project.mockCoach.document_module.service;

import com.ai_project.mockCoach.document_module.dto.DocumentResponse;
import com.ai_project.mockCoach.document_module.dto.DocumentStatusResponse;
import com.ai_project.mockCoach.document_module.enums.DocumentType;

import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface DocumentService {

    DocumentResponse uploadDocument(
            UUID sessionId,
            MultipartFile file,
            DocumentType documentType,
            Authentication authentication
    );

    List<DocumentResponse> getSessionDocuments(
            UUID sessionId,
            Authentication authentication
    );

    DocumentResponse getDocument(
            UUID documentId,
            Authentication authentication
    );

    DocumentStatusResponse getDocumentStatus(
            UUID documentId,
            Authentication authentication
    );

    void deleteDocument(
            UUID documentId,
            Authentication authentication
    );

    DocumentResponse reprocessDocument(
            UUID documentId,
            Authentication authentication
    );
}
