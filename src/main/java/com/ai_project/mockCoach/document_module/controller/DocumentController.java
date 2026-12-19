package com.ai_project.mockCoach.document_module.controller;

import com.ai_project.mockCoach.document_module.dto.DocumentResponse;
import com.ai_project.mockCoach.document_module.dto.DocumentStatusResponse;
import com.ai_project.mockCoach.document_module.enums.DocumentType;
import com.ai_project.mockCoach.document_module.service.DocumentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(
        name = "Document Management",
        description = "APIs for uploading and managing resumes and job descriptions"
)
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {

    private final DocumentService documentService;

    // --------------------------------------------------
    // 1. UPLOAD DOCUMENT
    // --------------------------------------------------

    @PostMapping(
            value = "/sessions/{sessionId}/documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @Operation(
            summary = "Upload document",
            description = "Upload a resume or job description for an interview session"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Document uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid document or request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Session not found")
    })
    public ResponseEntity<DocumentResponse> uploadDocument(

            @PathVariable UUID sessionId,

            @RequestParam("file") @NotNull MultipartFile file,

            @RequestParam("documentType") DocumentType documentType,

            Authentication authentication
    ) {

        DocumentResponse response = documentService.uploadDocument(
                sessionId,
                file,
                documentType,
                authentication
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // --------------------------------------------------
    // 2. GET ALL DOCUMENTS FOR A SESSION
    // --------------------------------------------------

    @GetMapping("/sessions/{sessionId}/documents")
    @Operation(
            summary = "Get session documents",
            description = "Returns all documents uploaded for a particular interview session"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Documents retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Session not found")
    })
    public ResponseEntity<List<DocumentResponse>> getSessionDocuments(

            @PathVariable UUID sessionId,

            Authentication authentication
    ) {

        return ResponseEntity.ok(
                documentService.getSessionDocuments(
                        sessionId,
                        authentication
                )
        );
    }

    // --------------------------------------------------
    // 3. GET DOCUMENT BY ID
    // --------------------------------------------------

    @GetMapping("/documents/{documentId}")
    @Operation(
            summary = "Get document details",
            description = "Fetches metadata for a particular uploaded document"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Document retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<DocumentResponse> getDocument(

            @PathVariable UUID documentId,

            Authentication authentication
    ) {

        return ResponseEntity.ok(
                documentService.getDocument(
                        documentId,
                        authentication
                )
        );
    }

    // --------------------------------------------------
    // 4. GET DOCUMENT PROCESSING STATUS
    // --------------------------------------------------

    @GetMapping("/documents/{documentId}/status")
    @Operation(
            summary = "Get document processing status",
            description = "Checks whether the document is uploaded, processing, indexed, ready or failed"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Document status retrieved"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<DocumentStatusResponse> getDocumentStatus(

            @PathVariable UUID documentId,

            Authentication authentication
    ) {

        return ResponseEntity.ok(
                documentService.getDocumentStatus(
                        documentId,
                        authentication
                )
        );
    }

    // --------------------------------------------------
    // 5. DELETE DOCUMENT
    // --------------------------------------------------

    @DeleteMapping("/documents/{documentId}")
    @Operation(
            summary = "Delete document",
            description = "Deletes a document and schedules cleanup of its stored file and vector data"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Document deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    public ResponseEntity<Void> deleteDocument(

            @PathVariable UUID documentId,

            Authentication authentication
    ) {

        documentService.deleteDocument(
                documentId,
                authentication
        );

        return ResponseEntity.noContent().build();
    }

    // --------------------------------------------------
    // 6. REPROCESS DOCUMENT
    // --------------------------------------------------

    @PostMapping("/documents/{documentId}/reprocess")
    @Operation(
            summary = "Reprocess document",
            description = "Schedules extraction, chunking and embedding generation again for a document"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Document reprocessing accepted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Document not found"),
            @ApiResponse(responseCode = "409", description = "Document cannot be reprocessed in its current state")
    })
    public ResponseEntity<DocumentResponse> reprocessDocument(

            @PathVariable UUID documentId,

            Authentication authentication
    ) {

        DocumentResponse response = documentService.reprocessDocument(
                documentId,
                authentication
        );

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(response);
    }
}
