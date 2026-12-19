
package com.ai_project.mockCoach.document_module.repository;

import com.ai_project.mockCoach.document_module.entity.DocumentEntity;
import com.ai_project.mockCoach.document_module.enums.DocumentType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository
        extends JpaRepository<DocumentEntity, UUID> {

    List<DocumentEntity> findBySession_IdOrderByCreatedAtDesc(
            UUID sessionId
    );

    Optional<DocumentEntity> findByIdAndUser_Email(
            UUID documentId,
            String email
    );

    List<DocumentEntity> findBySession_IdAndUser_Email(
            UUID sessionId,
            String email
    );

    boolean existsBySession_IdAndDocumentType(
            UUID sessionId,
            DocumentType documentType
    );
}
