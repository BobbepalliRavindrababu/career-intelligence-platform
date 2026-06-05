package com.careerintel.platform.service;

import com.careerintel.platform.repository.ResumeEmbeddingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CareerIntelligenceEngine {

    private final MarketIntelligenceService marketIntelligenceService;
    private final GeminiService geminiService;
    private final ResumeEmbeddingRepository resumeEmbeddingRepository;

    public CareerIntelligenceEngine(MarketIntelligenceService marketIntelligenceService, 
                                    GeminiService geminiService,
                                    ResumeEmbeddingRepository resumeEmbeddingRepository) {
        this.marketIntelligenceService = marketIntelligenceService;
        this.geminiService = geminiService;
        this.resumeEmbeddingRepository = resumeEmbeddingRepository;
    }

    // Added throws Exception to safely pass errors to the controller
    public String executeCareerAnalysis(String resumeText, String targetRole) throws Exception {
        Long currentResumeId = 1L; 
        
        String[] chunks = resumeText.split("(?<=\\n\\n)|(?<=\\.\\s)");
        
        for (String chunk : chunks) {
            if (chunk.trim().length() > 50) { 
                String vectorString = geminiService.generateEmbedding(chunk.trim());
                if (vectorString != null) {
                    resumeEmbeddingRepository.saveWithVector(currentResumeId, chunk.trim(), vectorString);
                }
            }
        }

        String liveMarketContext = marketIntelligenceService.fetchLiveMarketData(targetRole);

        String systemPrompt = """
            You are the core engine of an enterprise-level Career Intelligence Platform. 
            Analyze the user's resume content against the live target market job postings provided.
            
            You MUST return a raw, single JSON string with exactly the following structure. Do not wrap it in markdown formatting like ```json.
            
            Expected JSON Format:
            {
              "matchScore": 75,
              "matchingSkills": ["Java", "Spring Boot"],
              "missingSkills": ["Docker", "AWS Kafka"],
              "learningRoadmap": {
                 "Week 1": "Docker fundamentals.",
                 "Week 2": "Kafka basic streaming."
              },
              "interviewGuide": {
                 "dsaPatterns": ["Sliding Window"],
                 "systemDesign": ["Rate Limiters"]
              }
            }
            """;

        String userPayload = String.format("TARGET ROLE: %s\n\nRESUME TEXT:\n%s\n\nLIVE MARKET DATA:\n%s", 
                targetRole, resumeText, liveMarketContext);

        return geminiService.generateCareerInsights(systemPrompt, userPayload);
    }
    
    // Added throws Exception to safely pass errors to the controller
    public String chatWithAssistant(String userMessage, String previousAnalysisContext) throws Exception {
        Long currentResumeId = 1L; 
        
        String questionEmbedding = geminiService.generateEmbedding(userMessage);
        
        StringBuilder relevantResumeContext = new StringBuilder();
        if (questionEmbedding != null) {
            List<String> similarChunks = resumeEmbeddingRepository.findSimilarChunks(currentResumeId, questionEmbedding, 3);
            for (String chunk : similarChunks) {
                relevantResumeContext.append("- ").append(chunk).append("\n");
            }
        }

        String systemPrompt = """
            You are an expert Career Intelligence Assistant.
            You are talking to a candidate. You have their recent resume analysis and relevant raw excerpts from their actual resume.
            Answer their question directly, accurately, and concisely.
            If they ask about specific experiences, use the 'RELEVANT RESUME EXCERPTS' to prove your point.
            Return ONLY plain text. No markdown, no JSON formatting.
            """;

        String userPayload = String.format("CANDIDATE QUESTION: %s\n\nPREVIOUS ANALYSIS:\n%s\n\nRELEVANT RESUME EXCERPTS:\n%s", 
                userMessage, previousAnalysisContext, relevantResumeContext.toString());

        return geminiService.generateCareerInsights(systemPrompt, userPayload);
    }
}