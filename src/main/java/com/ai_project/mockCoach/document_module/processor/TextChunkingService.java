
package com.ai_project.mockCoach.document_module.processor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextChunkingService {

    @Value("${app.documents.chunk-size:800}")
    private int chunkSize;

    @Value("${app.documents.chunk-overlap:120}")
    private int chunkOverlap;

    public List<String> splitIntoChunks(String text) {

        List<String> chunks = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return chunks;
        }

        if (chunkSize <= 0 || chunkOverlap < 0
                || chunkOverlap >= chunkSize) {
            throw new IllegalStateException(
                    "Invalid chunking configuration"
            );
        }

        int start = 0;

        while (start < text.length()) {

            int end = Math.min(
                    start + chunkSize,
                    text.length()
            );

            // Avoid cutting a sentence where possible
            if (end < text.length()) {
                int boundary = text.lastIndexOf(' ', end);

                if (boundary > start + chunkSize / 2) {
                    end = boundary;
                }
            }

            String chunk = text.substring(start, end).trim();

            if (!chunk.isBlank()) {
                chunks.add(chunk);
            }

            if (end >= text.length()) {
                break;
            }

            start = end - chunkOverlap;
        }

        return chunks;
    }
}
