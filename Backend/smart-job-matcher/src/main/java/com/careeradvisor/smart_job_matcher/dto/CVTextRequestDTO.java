package com.careeradvisor.smart_job_matcher.dto;

import jakarta.validation.constraints.NotBlank;

public class CVTextRequestDTO {

    @NotBlank(message = "CV text cannot be empty")
    private String text;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
