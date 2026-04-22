package com.careeradvisor.smart_job_matcher.util;

import com.careeradvisor.smart_job_matcher.config.OllamaConfigProperties;
import com.careeradvisor.smart_job_matcher.dto.OllamaRequest;
import com.careeradvisor.smart_job_matcher.dto.OllamaResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Component
public class OllamaHttpClient {

    private static final Logger logger = LoggerFactory.getLogger(OllamaHttpClient.class);

    private final RestTemplate restTemplate;
    private final OllamaConfigProperties config;

    public OllamaHttpClient(RestTemplate restTemplate, OllamaConfigProperties config) {
        this.restTemplate = restTemplate;
        this.config = config;
    }

    /**
     * Calls Ollama API with the given prompt and returns the response.
     * Returns Optional.empty() if connection fails or timeout occurs.
     */
    public Optional<OllamaResponse> callOllama(String prompt, int maxRetries) {
        String url = config.getEndpoint() + "/api/generate";
        OllamaRequest request = new OllamaRequest(config.getModel(), prompt, config.isStream());

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                long startTime = System.currentTimeMillis();
                logger.debug("[OLLAMA_REQUEST:{}] URL: {}, Model: {}, Prompt length: {}",
                        attempt, url, config.getModel(), prompt.length());

                OllamaResponse response = restTemplate.postForObject(url, request, OllamaResponse.class);

                long duration = System.currentTimeMillis() - startTime;
                logger.debug("[OLLAMA_RESPONSE] Duration: {}ms, Response length: {}, Done: {}",
                        duration, response != null ? response.getResponse().length() : 0,
                        response != null && response.isDone());

                return Optional.of(response);

            } catch (RestClientException e) {
                logger.warn("[OLLAMA_ERROR:{}] Attempt {}/{} failed: {} - {}",
                        e.getClass().getSimpleName(), attempt, maxRetries, e.getMessage(), 
                        attempt < maxRetries ? "retrying..." : "giving up");

                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(1000 * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        logger.warn("Retry sleep interrupted");
                        break;
                    }
                }
            }
        }

        logger.error("[OLLAMA_FAILED] All {} attempts failed. Returning empty.", maxRetries);
        return Optional.empty();
    }

    /**
     * Simpler version with default 3 retries.
     */
    public Optional<OllamaResponse> callOllama(String prompt) {
        return callOllama(prompt, 3);
    }

    /**
     * Checks if Ollama is reachable.
     */
    public boolean isOllamaAvailable() {
        String healthUrl = config.getEndpoint() + "/api/tags";
        try {
            restTemplate.getForObject(healthUrl, Object.class);
            logger.info("[OLLAMA_HEALTH] Ollama is available at {}", config.getEndpoint());
            return true;
        } catch (RestClientException e) {
            logger.warn("[OLLAMA_HEALTH] Ollama not available: {}", e.getMessage());
            return false;
        }
    }
}
