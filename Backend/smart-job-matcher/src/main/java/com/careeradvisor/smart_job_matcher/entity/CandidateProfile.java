package com.careeradvisor.smart_job_matcher.entity;

import java.util.List;

public class CandidateProfile {

    private List<String> skills;
    private String role;
    private String sector;
    private int yearsExperience;
    private String level;

    public CandidateProfile(List<String> skills, String role, String sector, int yearsExperience, String level) {
        this.skills = skills;
        this.role = role;
        this.sector = sector;
        this.yearsExperience = yearsExperience;
        this.level = level;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public int getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(int yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }
}
