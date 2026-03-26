package com.careeradvisor.smart_job_matcher.entity;

import java.util.List;

public class JobOffer {
    private String title;
    private String level;
    private String sector;
    private String role;
    private List<String> skills;

    // Posibles filtros adicionales
    private String location;
    private String typeJob ; // Presencial, remoto, híbrido

    public JobOffer(String title,String level,String sector, String role ,List<String> skills) {
        this.title = title;
        this.level = level;
        this.sector = sector;
        this.role = role;
        this.skills = skills;
    }

    public String getTitle() { return title; }

    public String getLevel() { return level; }

    public List<String> getSkills() { return skills; }

    public String getSector() { return sector; }

    public String getRole() { return role; }
}
