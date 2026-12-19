package com.ai_project.mockCoach.document_module.event;

import com.ai_project.mockCoach.document_module.processor.DocumentProcessingService;

import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class DocumentProcessingEventListener {

    private final DocumentProcessingService processingService;

    @Async("documentExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDocumentUploaded(DocumentUploadedEvent event) {

        processingService.processDocumentAsync(event.documentId());
    }
}