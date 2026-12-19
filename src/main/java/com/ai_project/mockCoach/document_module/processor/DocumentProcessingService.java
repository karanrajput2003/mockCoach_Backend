
package com.ai_project.mockCoach.document_module.processor;

import com.ai_project.mockCoach.document_module.entity.DocumentEntity;
import com.ai_project.mockCoach.document_module.enums.DocumentStatus;
import com.ai_project.mockCoach.document_module.repository.DocumentRepository;
import com.ai_project.mockCoach.document_module.storage.ObjectStorageService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentProcessingService {

    private final DocumentRepository documentRepository;
    private final ObjectStorageService storageService;
    private final PdfExtractionService pdfExtractionService;
    private final TextChunkingService chunkingService;
    private final DocumentIndexingService indexingService;
    private final DocumentStatusService documentStatusService;

    @Async("documentExecutor")
    public void processDocumentAsync(UUID documentId) {

        log.info("Starting document processing: {}", documentId);

        try {
            processDocument(documentId);

            log.info(
                    "Document processing completed successfully: {}",
                    documentId
            );

        } catch (Exception ex) {

            log.error(
                    "Document processing failed: {}",
                    documentId,
                    ex
            );

            try {
                documentStatusService.markFailed(
                        documentId,
                        ex.getMessage()
                );

            } catch (Exception statusException) {

                log.error(
                        "Failed to update document status to FAILED: {}",
                        documentId,
                        statusException
                );
            }
        }
    }

    /**
     * Processes the document:
     * 1. Download PDF from MinIO.
     * 2. Extract text.
     * 3. Split text into chunks.
     * 4. Generate embeddings and save to pgvector.
     * 5. Update document status.
     */
    private void processDocument(UUID documentId) {

        // Fetch document metadata from PostgreSQL.
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Document not found: " + documentId
                        )
                );

        // STEP 1: Mark as PROCESSING.
        documentStatusService.updateStatus(
                documentId,
                DocumentStatus.PROCESSING
        );

        try (InputStream inputStream =
                     storageService.download(document.getStorageKey())) {

            // STEP 2: Download PDF.
            byte[] pdfBytes = inputStream.readAllBytes();

            if (pdfBytes.length == 0) {
                throw new IllegalStateException(
                        "Downloaded PDF is empty"
                );
            }

            log.info(
                    "PDF downloaded successfully. Document: {}, Size: {} bytes",
                    documentId,
                    pdfBytes.length
            );

            // STEP 3: Extract PDF text.
            String extractedText =
                    pdfExtractionService.extractText(pdfBytes);

            if (extractedText == null || extractedText.isBlank()) {
                throw new IllegalStateException(
                        "No text could be extracted from PDF"
                );
            }

            log.info(
                    "PDF text extracted successfully. Document: {}, Characters: {}",
                    documentId,
                    extractedText.length()
            );

            documentStatusService.updateStatus(
                    documentId,
                    DocumentStatus.EXTRACTED
            );

            // STEP 4: Split extracted text into chunks.
            List<String> chunks =
                    chunkingService.splitIntoChunks(extractedText);

            if (chunks == null || chunks.isEmpty()) {
                throw new IllegalStateException(
                        "No document chunks generated"
                );
            }

            log.info(
                    "Document split into {} chunks: {}",
                    chunks.size(),
                    documentId
            );

            // STEP 5: Generate embeddings and index chunks.
            documentStatusService.updateStatus(
                    documentId,
                    DocumentStatus.INDEXING
            );

            int totalChunks =
                    indexingService.indexDocument(document, chunks);

            if (totalChunks <= 0) {
                throw new IllegalStateException(
                        "Document indexing returned zero chunks"
                );
            }

            // STEP 6: Mark document as READY.
            documentStatusService.markReady(
                    documentId,
                    totalChunks
            );

            log.info(
                    "Document indexed successfully. Document: {}, Total chunks: {}",
                    documentId,
                    totalChunks
            );

        } catch (Exception ex) {

            throw new RuntimeException(
                    "Document processing failed: " + ex.getMessage(),
                    ex
            );
        }
    }
}
