
package com.ai_project.mockCoach.document_module.processor;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class PdfExtractionService {

    public String extractText(byte[] fileBytes) {

        try (PDDocument document = Loader.loadPDF(fileBytes)) {

            if (document.isEncrypted()) {
                throw new IllegalArgumentException(
                        "Encrypted PDF files are not supported"
                );
            }

            PDFTextStripper stripper = new PDFTextStripper();

            String text = stripper.getText(document);

            if (text == null || text.isBlank()) {
                throw new IllegalArgumentException(
                        "No readable text found in PDF"
                );
            }

            return text
                    .replaceAll("[\\r\\t]+", " ")
                    .replaceAll(" +", " ")
                    .trim();

        } catch (IOException ex) {
            throw new RuntimeException(
                    "Unable to extract PDF text", ex
            );
        }
    }
}
