package com.ai_project.mockCoach.document_module.mapper;

import com.ai_project.mockCoach.document_module.dto.DocumentResponse;
import com.ai_project.mockCoach.document_module.dto.DocumentStatusResponse;
import com.ai_project.mockCoach.document_module.entity.DocumentEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DocumentMapper {

    // Entity to DocumentResponse
    @Mapping(target = "id", source = "id")
    @Mapping(target = "sessionId", source = "session.id")
    @Mapping(target = "documentType", source = "documentType")
    @Mapping(target = "originalFileName", source = "originalFileName")
    @Mapping(target = "contentType", source = "contentType")
    @Mapping(target = "fileSize", source = "fileSize")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "processingError", source = "processingError")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    DocumentResponse toResponse(DocumentEntity entity);


    // Entity to DocumentStatusResponse
    @Mapping(target = "documentId", source = "id")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "processingError", source = "processingError")
    @Mapping(target = "updatedAt", source = "updatedAt")
    DocumentStatusResponse toStatusResponse(DocumentEntity entity);
}