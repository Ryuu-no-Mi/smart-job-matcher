package com.careeradvisor.smart_job_matcher.service;

import com.careeradvisor.smart_job_matcher.config.OllamaConfigProperties;
import com.careeradvisor.smart_job_matcher.dto.OllamaResponse;
import com.careeradvisor.smart_job_matcher.dto.ProfileClassification;
import com.careeradvisor.smart_job_matcher.util.OllamaHttpClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class OllamaClassificationService {

    private static final Logger logger = LoggerFactory.getLogger(OllamaClassificationService.class);

    private final OllamaHttpClient ollamaClient;
    private final OllamaPromptBuilder promptBuilder;
    private final OllamaConfigProperties config;
    private final ObjectMapper objectMapper;

    public OllamaClassificationService(OllamaHttpClient ollamaClient,
                                       OllamaPromptBuilder promptBuilder,
                                       OllamaConfigProperties config) {
        this.ollamaClient = ollamaClient;
        this.promptBuilder = promptBuilder;
        this.config = config;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Analyzes a CV using Ollama to extract intelligent profile classification.
     * Returns fallback ProfileClassification if Ollama fails or classification is disabled.
     */
    public ProfileClassification analyzeProfile(String cvText, List<String> extractedSkills) {
        // Check if AI classification is enabled
        if (!config.isClassificationEnabled()) {
            logger.debug("[OLLAMA_CLASSIFICATION] AI classification disabled. Using fallback.");
            return createFallbackClassification(extractedSkills);
        }

        // Check Ollama availability
        if (!ollamaClient.isOllamaAvailable()) {
            logger.warn("[OLLAMA_CLASSIFICATION] Ollama not available. Using fallback.");
            return createFallbackClassification(extractedSkills);
        }

        // Truncate CV if needed
        String truncatedCv = truncateCv(cvText, config.getMaxCvLength());

        try {
            // Build and send prompt to Ollama
            String prompt = promptBuilder.buildClassificationPrompt(truncatedCv, extractedSkills);
            Optional<OllamaResponse> response = ollamaClient.callOllama(prompt);

            if (response.isEmpty()) {
                logger.warn("[OLLAMA_CLASSIFICATION] Ollama returned no response. Using fallback.");
                return createFallbackClassification(extractedSkills);
            }

            // Parse Ollama response (expecting JSON)
            String ollamaText = response.get().getResponse();
            ProfileClassification classification = parseOllamaResponse(ollamaText);

            if (classification == null) {
                logger.warn("[OLLAMA_CLASSIFICATION] Failed to parse Ollama response. Using fallback.");
                return createFallbackClassification(extractedSkills);
            }

            logger.info("[OLLAMA_CLASSIFICATION] Successfully classified: sector={}, role={}, level={}",
                    classification.getSector(), classification.getMainRole(), classification.getLevel());

            return classification;

        } catch (Exception e) {
            logger.error("[OLLAMA_CLASSIFICATION] Unexpected error during classification", e);
            return createFallbackClassification(extractedSkills);
        }
    }

    /**
     * Parses JSON response from Ollama into ProfileClassification.
     * Extracts JSON block from response and parses it.
     */
    private ProfileClassification parseOllamaResponse(String responseText) {
        try {
            // Try to extract JSON from response (in case Ollama returns extra text)
            String jsonText = extractJsonFromResponse(responseText);

            if (jsonText == null || jsonText.isEmpty()) {
                logger.warn("[OLLAMA_PARSE] No JSON found in response");
                return null;
            }

            ProfileClassification classification = objectMapper.readValue(jsonText, ProfileClassification.class);
            return classification;

        } catch (Exception e) {
            logger.error("[OLLAMA_PARSE] Error parsing JSON response: {}", e.getMessage());
            logger.debug("[OLLAMA_PARSE] Full response: {}", responseText);
            return null;
        }
    }

    /**
     * Extracts JSON object from response text.
     * Looks for {... } or response might already be pure JSON.
     */
    private String extractJsonFromResponse(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }

        int jsonStart = text.indexOf('{');
        int jsonEnd = text.lastIndexOf('}');

        if (jsonStart >= 0 && jsonEnd > jsonStart) {
            return text.substring(jsonStart, jsonEnd + 1);
        }

        return null;
    }

    /**
     * Creates a fallback classification when Ollama is unavailable.
     * Uses basic heuristics based on extracted skills and skill count.
     */
    private ProfileClassification createFallbackClassification(List<String> skills) {
        ProfileClassification classification = new ProfileClassification();
        classification.setYearsExperienceAccurate(-1);
        classification.setConfidence(0.3); // Low confidence for fallback
        classification.setAnalysisJustification("Fallback: Ollama unavailable, using keyword heuristics");

        // Determine sector from skills
        if (containsAnySkill(skills, "java", "spring", "python", "javascript", "react", "docker", "kubernetes")) {
            classification.setSector("IT");
            classification.setMainRole("backend");
        } else if (containsAnySkill(skills, "python", "sql", "power bi", "analytics")) {
            classification.setSector("Data");
            classification.setMainRole("analysis");
        } else if (containsAnySkill(skills, "hospitality", "restaurant", "service")) {
            classification.setSector("Hostelería");
            classification.setMainRole("sala");
        } else {
            classification.setSector("Unknown");
            classification.setMainRole("unknown");
        }

        // Determine level from skill count
        if (skills.size() >= 8) {
            classification.setLevel("senior");
        } else if (skills.size() >= 4) {
            classification.setLevel("mid");
        } else {
            classification.setLevel("junior");
        }

        classification.setSecondaryRoles(new ArrayList<>());
        return classification;
    }

    /**
     * Truncates CV text to maximum length.
     */
    private String truncateCv(String cvText, int maxLength) {
        if (cvText == null) {
            return "";
        }

        if (cvText.length() <= maxLength) {
            return cvText;
        }

        String truncated = cvText.substring(0, maxLength);
        logger.debug("[OLLAMA_CLASSIFICATION] CV truncated from {} to {} characters",
                cvText.length(), maxLength);
        return truncated;
    }

    /**
     * Helper to check if skills list contains any of the given keywords.
     */
    private boolean containsAnySkill(List<String> skills, String... keywords) {
        for (String skill : skills) {
            for (String keyword : keywords) {
                if (skill.toLowerCase().contains(keyword.toLowerCase())) {
                    return true;
                }
            }
        }
        return false;
    }
}
