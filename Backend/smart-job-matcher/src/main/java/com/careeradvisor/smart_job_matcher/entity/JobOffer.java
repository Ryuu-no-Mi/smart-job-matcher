package com.careeradvisor.smart_job_matcher.entity;

import java.util.List;

public class JobOffer {
    private String title;
    private String level;
    private List<String> skills;

    public JobOffer(String title,String level , List<String> skills) {
        this.title = title;
        this.level = level;
        this.skills = skills;
    }

    public String getTitle() { return title; }

    public String getLevel() { return level; }

    public List<String> getSkills() { return skills; }
}
