package com.careeradvisor.smart_job_matcher.entity;

import java.util.List;

public class JobOffer {
    private String title;
    private List<String> skills;

    public JobOffer(String title, List<String> skills) {
        this.title = title;
        this.skills = skills;
    }

    public String getTitle() { return title; }
    public List<String> getSkills() { return skills; }
}
