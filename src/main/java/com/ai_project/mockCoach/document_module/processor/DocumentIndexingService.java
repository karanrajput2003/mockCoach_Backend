
package com.ai_project.mockCoach.document_module.processor;

import com.ai_project.mockCoach.document_module.entity.DocumentEntity;

import lombok.RequiredArgsConstructor;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentIndexingService {

    private final VectorStore vectorStore;

    public int indexDocument(
            DocumentEntity entity,
            List<String> chunks
    ) {

        List<Document> documents = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            Map<String, Object> metadata = new HashMap<>();

            metadata.put("documentId", entity.getId().toString());
            metadata.put("sessionId", entity.getSession().getId().toString());
            metadata.put("userId", entity.getUser().getId().toString());
            metadata.put("documentType", entity.getDocumentType().name());
            metadata.put("chunkNumber", i + 1);

            Document vectorDocument = new Document(
                    UUID.randomUUID().toString(),
                    chunks.get(i),
                    metadata
            );

            documents.add(vectorDocument);
        }

        if (!documents.isEmpty()) {
            vectorStore.add(documents);
        }

        return documents.size();
    }
}
