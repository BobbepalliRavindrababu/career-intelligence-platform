package com.careerintel.platform.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public class PdfParsingService {
    
    private final Tika tika = new Tika();
    
    /**
     * Extracts plain text content from an uploaded PDF file.
     * Uses Apache Tika for robust PDF parsing.
     */
    public String extractTextFromPdf(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream()) {
            String extractedText = tika.parseToString(inputStream);
            
            if (extractedText == null || extractedText.trim().isEmpty()) {
                throw new IOException("Failed to extract text from PDF: file appears to be empty or corrupted.");
            }
            
            return extractedText;
        } catch (Exception e) {
            throw new IOException("Error parsing PDF file: " + e.getMessage(), e);
        }
    }
}
