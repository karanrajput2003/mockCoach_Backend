
package com.ai_project.mockCoach.document_module.processor;

import com.ai_project.mockCoach.document_module.entity.DocumentEntity;
import com.ai_project.mockCoach.document_module.enums.DocumentStatus;
import com.ai_project.mockCoach.document_module.repository.DocumentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentStatusService {

    private final DocumentRepository documentRepository;

    @Transactional
    public void updateStatus(
            UUID documentId,
            DocumentStatus status
    ) {

        DocumentEntity document = getDocument(documentId);

        document.setStatus(status);
        document.setProcessingError(null);

        log.info(
                "Document {} status updated to {}",
                documentId,
                status
        );
    }

    @Transactional
    public void markReady(
            UUID documentId,
            int totalChunks
    ) {

        DocumentEntity document = getDocument(documentId);

        document.setStatus(DocumentStatus.READY);
        document.setTotalChunks(totalChunks);
        document.setProcessingError(null);

        log.info(
                "Document {} marked READY with {} chunks",
                documentId,
                totalChunks
        );
    }

    @Transactional
    public void markFailed(
            UUID documentId,
            String errorMessage
    ) {

        DocumentEntity document = getDocument(documentId);

        String message = errorMessage == null
                ? "Document processing failed"
                : errorMessage;

        document.setStatus(DocumentStatus.FAILED);
        document.setProcessingError(
                message.substring(0, Math.min(message.length(), 1000))
        );

        log.error(
                "Document {} marked FAILED: {}",
                documentId,
                message
        );
    }

    private DocumentEntity getDocument(UUID documentId) {

        return documentRepository.findById(documentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Document not found: " + documentId
                        )
                );
    }
}
