
package com.ai_project.mockCoach.document_module.service.impl;

import com.ai_project.mockCoach.document_module.dto.DocumentResponse;
import com.ai_project.mockCoach.document_module.dto.DocumentStatusResponse;
import com.ai_project.mockCoach.document_module.entity.DocumentEntity;
import com.ai_project.mockCoach.document_module.enums.DocumentStatus;
import com.ai_project.mockCoach.document_module.enums.DocumentType;
import com.ai_project.mockCoach.document_module.event.DocumentUploadedEvent;
import com.ai_project.mockCoach.document_module.mapper.DocumentMapper;
import com.ai_project.mockCoach.document_module.processor.DocumentProcessingService;
import com.ai_project.mockCoach.document_module.repository.DocumentRepository;
import com.ai_project.mockCoach.document_module.service.DocumentService;
import com.ai_project.mockCoach.document_module.storage.ObjectStorageService;

import com.ai_project.mockCoach.session_module.entity.SessionEntity;
import com.ai_project.mockCoach.session_module.repository.SessionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final SessionRepository sessionRepository;
    private final ObjectStorageService storageService;
    private final ApplicationEventPublisher eventPublisher;
    private final DocumentProcessingService processingService;
    private final VectorStore vectorStore;
    private final DocumentMapper documentMapper;

    @Value("${app.documents.max-file-size:5242880}")
    private long maxFileSize;

    @Override
    @Transactional
    public DocumentResponse uploadDocument(
            UUID sessionId,
            MultipartFile file,
            DocumentType documentType,
            Authentication authentication
    ) {

        String email = authentication.getName();

        SessionEntity session = sessionRepository
                .findByIdAndUserEntity_Email(sessionId, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Session not found")
                );

        validateFile(file);

        UUID storageId = UUID.randomUUID();

        String storageKey = sessionId + "/" + storageId + ".pdf";

        try {
            byte[] bytes = file.getBytes();

            storageService.upload(
                    storageKey,
                    new ByteArrayInputStream(bytes),
                    bytes.length,
                    "application/pdf"
            );

            DocumentEntity entity = new DocumentEntity();

            entity.setSession(session);
            entity.setUser(session.getUserEntity());
            entity.setDocumentType(documentType);
            entity.setOriginalFileName(file.getOriginalFilename());
            entity.setContentType("application/pdf");
            entity.setFileSize(file.getSize());
            entity.setStorageKey(storageKey);
            entity.setStatus(DocumentStatus.UPLOADED);

            DocumentEntity saved = documentRepository.saveAndFlush(entity);

            eventPublisher.publishEvent(
                    new DocumentUploadedEvent(saved.getId())
            );

            return documentMapper.toResponse(saved);

        } catch (IOException ex) {
            throw new RuntimeException("Unable to read uploaded file", ex);
        } catch (RuntimeException ex) {
            // Avoid leaving an orphaned MinIO object if DB persistence fails.
            try {
                storageService.delete(storageKey);
            } catch (Exception cleanupError) {
                ex.addSuppressed(cleanupError);
            }
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getSessionDocuments(
            UUID sessionId,
            Authentication authentication
    ) {

        String email = authentication.getName();

        sessionRepository.findByIdAndUserEntity_Email(sessionId, email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Session not found")
                );

        return documentRepository
                .findBySession_IdAndUser_Email(sessionId, email)
                .stream()
                .map(documentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getDocument(
            UUID documentId,
            Authentication authentication
    ) {

        return documentMapper.toResponse(
                getOwnedDocument(documentId, authentication)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentStatusResponse getDocumentStatus(
            UUID documentId,
            Authentication authentication
    ) {

        return documentMapper.toStatusResponse(
                getOwnedDocument(documentId, authentication)
        );
    }

    @Override
    @Transactional
    public void deleteDocument(
            UUID documentId,
            Authentication authentication
    ) {

        DocumentEntity entity =
                getOwnedDocument(documentId, authentication);

        // Mark it first so it cannot be used for new retrievals.
        entity.setStatus(DocumentStatus.DELETING);
        documentRepository.saveAndFlush(entity);

        // Remove associated vectors using the document metadata filter.
        Filter.Expression filter = new Filter.Expression(
                Filter.ExpressionType.EQ,
                new Filter.Key("documentId"),
                new Filter.Value(documentId.toString())
        );

        vectorStore.delete(filter);

        storageService.delete(entity.getStorageKey());

        documentRepository.delete(entity);
    }

    @Override
    @Transactional
    public DocumentResponse reprocessDocument(
            UUID documentId,
            Authentication authentication
    ) {

        DocumentEntity entity =
                getOwnedDocument(documentId, authentication);

        if (entity.getStatus() == DocumentStatus.PROCESSING
                || entity.getStatus() == DocumentStatus.INDEXING
                || entity.getStatus() == DocumentStatus.DELETING) {

            throw new IllegalStateException(
                    "Document cannot be reprocessed in its current state"
            );
        }

        // Remove any previous partial indexing before retrying.
        Filter.Expression filter = new Filter.Expression(
                Filter.ExpressionType.EQ,
                new Filter.Key("documentId"),
                new Filter.Value(documentId.toString())
        );

        vectorStore.delete(filter);

        entity.setStatus(DocumentStatus.UPLOADED);
        entity.setProcessingError(null);
        entity.setTotalChunks(null);

        DocumentEntity saved = documentRepository.saveAndFlush(entity);

        eventPublisher.publishEvent(
                new DocumentUploadedEvent(saved.getId())
        );

        return documentMapper.toResponse(saved);
    }

    private DocumentEntity getOwnedDocument(
            UUID documentId,
            Authentication authentication
    ) {

        return documentRepository
                .findByIdAndUser_Email(
                        documentId,
                        authentication.getName()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Document not found")
                );
    }

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("Maximum file size exceeded");
        }

        if (file.getOriginalFilename() == null
                || !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        try {
            byte[] header = file.getBytes();

            if (header.length < 5
                    || header[0] != '%'
                    || header[1] != 'P'
                    || header[2] != 'D'
                    || header[3] != 'F'
                    || header[4] != '-') {

                throw new IllegalArgumentException(
                        "Invalid PDF file signature"
                );
            }

        } catch (IOException ex) {
            throw new RuntimeException("Unable to validate uploaded file", ex);
        }
    }
}
