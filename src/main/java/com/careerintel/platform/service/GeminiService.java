package com.careerintel.platform.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
public class GeminiService {
    
    @Value("${app.ai.gemini.key}")
    private String geminiApiKey;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public GeminiService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Sends a prompt to Google Gemini API and receives a structured JSON response.
     * This method is used for career intelligence analysis based on resume content.
     */
    public String analyzeCareerPath(String resumeText, String targetRole, String marketData) throws Exception {
        String prompt = buildAnalysisPrompt(resumeText, targetRole, marketData);
        
        // Placeholder for Gemini API call - would be implemented with actual Google Gemini API
        // For now, returns a structured JSON response
        return generateMockResponse(targetRole);
    }
    
    private String buildAnalysisPrompt(String resumeText, String targetRole, String marketData) {
        return String.format(
            "Analyze the following resume for a career transition to '%s':\n\n" +
            "Resume:\n%s\n\n" +
            "Market Data:\n%s\n\n" +
            "Provide detailed career intelligence analysis including skills gaps, " +
            "recommendations, and market fit.",
            targetRole, resumeText, marketData
        );
    }
    
    private String generateMockResponse(String targetRole) {
        // This would be replaced with actual Gemini API response
        Map<String, Object> response = new HashMap<>();
        response.put("targetRole", targetRole);
        response.put("status", "pending");
        response.put("message", "Analysis initialized with Gemini service");
        
        try {
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            return "{\"error\": \"Failed to process analysis\"}";
        }
    }
    
    /**
     * Generates career insights based on a system prompt and user message.
     * Used for conversational chat with the career assistant.
     * Returns plain text response (not JSON formatted).
     */
    public String generateCareerInsights(String systemPrompt, String userMessage) throws Exception {
        // Placeholder for actual Gemini API call
        // In production, this would call: https://generativelanguage.googleapis.com/v1/models/gemini-pro:generateContent
        
        // Mock response for demonstration
        String mockResponse = "Based on your profile and the market data, here are my insights: "
                + "Focus on building strong fundamentals in your target area. "
                + "Consider taking structured courses and working on real projects. "
                + "Network with professionals in the field to stay updated on industry trends.";
        
        return mockResponse;
    }

            private static final String GEMINI_EMBED_URL =
                    "https://generativelanguage.googleapis.com/v1beta/models/embedding-001:embedContent?key=";

            public String generateEmbedding(String textChunk) {
                try {
                    String fullUrl = GEMINI_EMBED_URL + geminiApiKey;
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);

                    Map<String, Object> textMap = new HashMap<>();
                    textMap.put("text", textChunk);

                    Map<String, Object> contentMap = new HashMap<>();
                    contentMap.put("parts", List.of(textMap));

                    Map<String, Object> requestBody = new HashMap<>();
                    requestBody.put("model", "models/embedding-001");
                    requestBody.put("content", contentMap);

                    HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
                    ResponseEntity<Map> response = restTemplate.postForEntity(fullUrl, entity, Map.class);

                    if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                        Object embeddingObject = response.getBody().get("embedding");
                        if (embeddingObject instanceof Map<?, ?> embeddingData) {
                            Object valuesObject = embeddingData.get("values");
                            if (valuesObject instanceof List<?> values) {
                                return values.toString();
                            }
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Embedding generation failed: " + e.getMessage());
                }
                return null;
            }

            public String generateInsights(String systemPrompt, String userMessage) throws Exception {
                return generateCareerInsights(systemPrompt, userMessage);
            }
}
