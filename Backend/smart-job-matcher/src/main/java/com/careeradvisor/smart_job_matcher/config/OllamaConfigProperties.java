package com.careeradvisor.smart_job_matcher.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ollama")
public class OllamaConfigProperties {

    private String endpoint;
    private String model;
    private int timeoutSeconds;
    private boolean classificationEnabled;
    private int maxCvLength;
    private boolean stream;

    public OllamaConfigProperties() {
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public boolean isClassificationEnabled() {
        return classificationEnabled;
    }

    public void setClassificationEnabled(boolean classificationEnabled) {
        this.classificationEnabled = classificationEnabled;
    }

    public int getMaxCvLength() {
        return maxCvLength;
    }

    public void setMaxCvLength(int maxCvLength) {
        this.maxCvLength = maxCvLength;
    }

    public boolean isStream() {
        return stream;
    }

    public void setStream(boolean stream) {
        this.stream = stream;
    }
}
