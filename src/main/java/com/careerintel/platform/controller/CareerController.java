package com.careerintel.platform.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.careerintel.platform.service.PdfParsingService;
import com.careerintel.platform.service.CareerIntelligenceEngine;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/career")
@CrossOrigin(origins = "*") // Prevents CORS blocks for your upcoming React frontend
public class CareerController {

    private final PdfParsingService pdfParsingService;
    private final CareerIntelligenceEngine careerIntelligenceEngine;

    // Constructor Injection (no Lombok required)
    public CareerController(PdfParsingService pdfParsingService, 
                           CareerIntelligenceEngine careerIntelligenceEngine) {
        this.pdfParsingService = pdfParsingService;
        this.careerIntelligenceEngine = careerIntelligenceEngine;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> analyzeProfile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("targetRole") String targetRole) {
        
        Map<String, Object> errorResponse = new HashMap<>();
        
        // 1. Validation checks
        if (file.isEmpty()) {
            errorResponse.put("error", "Please upload a valid, non-empty resume PDF file.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
        
        if (targetRole == null || targetRole.trim().isEmpty()) {
            errorResponse.put("error", "Target role cannot be blank.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }

        try {
            // 2. Extract plain text from the uploaded PDF resume
            String extractedResumeText = pdfParsingService.extractTextFromPdf(file);
            
            // 3. Process through the RAG engine (Tavily live search + Gemini evaluation)
            String rawJsonResponse = careerIntelligenceEngine.executeCareerAnalysis(extractedResumeText, targetRole);
            
            // 4. Return the raw JSON back to the client with correct headers
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(rawJsonResponse);

        } catch (Exception e) {
            errorResponse.put("error", "An internal error occurred while analyzing the profile.");
            errorResponse.put("details", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Data Transfer Object (DTO) for incoming chat requests.
     * Receives the user's message and context from the frontend.
     */
    public static class ChatRequest {
        public String message;
        public String context;

        // Default constructor (required for JSON deserialization)
        public ChatRequest() {
        }

        // Parameterized constructor
        public ChatRequest(String message, String context) {
            this.message = message;
            this.context = context;
        }

        // Getters and Setters
        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getContext() {
            return context;
        }

        public void setContext(String context) {
            this.context = context;
        }
    }

    /**
     * Chat endpoint: Handles conversational requests from the frontend.
     * Takes user message and previous analysis context, returns assistant response.
     */
    @PostMapping(value = "/chat", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> handleCareerChat(@RequestBody ChatRequest chatRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validation: Check if message is present and not empty
            if (chatRequest.message == null || chatRequest.message.trim().isEmpty()) {
                response.put("error", "Message cannot be empty.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            // Pass the user's message and their existing analysis back to the LLM
            String responseText = careerIntelligenceEngine.chatWithAssistant(
                    chatRequest.message, 
                    chatRequest.context != null ? chatRequest.context : ""
            );
            
            response.put("reply", responseText);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("error", "Chat service unavailable.");
            response.put("details", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}