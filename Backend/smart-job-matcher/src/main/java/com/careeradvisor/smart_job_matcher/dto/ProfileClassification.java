package com.careeradvisor.smart_job_matcher.dto;

import java.util.List;

public class ProfileClassification {

    private String sector;
    private String mainRole;
    private List<String> secondaryRoles;
    private String level;
    private int yearsExperienceAccurate;
    private List<String> seniorityIndicators;
    private double confidence;
    private String analysisJustification;

    public ProfileClassification() {
    }

    public ProfileClassification(String sector, String mainRole, String level, int yearsExperienceAccurate) {
        this.sector = sector;
        this.mainRole = mainRole;
        this.level = level;
        this.yearsExperienceAccurate = yearsExperienceAccurate;
        this.confidence = 0.0;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public String getMainRole() {
        return mainRole;
    }

    public void setMainRole(String mainRole) {
        this.mainRole = mainRole;
    }

    public List<String> getSecondaryRoles() {
        return secondaryRoles;
    }

    public void setSecondaryRoles(List<String> secondaryRoles) {
        this.secondaryRoles = secondaryRoles;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public int getYearsExperienceAccurate() {
        return yearsExperienceAccurate;
    }

    public void setYearsExperienceAccurate(int yearsExperienceAccurate) {
        this.yearsExperienceAccurate = yearsExperienceAccurate;
    }

    public List<String> getSeniorityIndicators() {
        return seniorityIndicators;
    }

    public void setSeniorityIndicators(List<String> seniorityIndicators) {
        this.seniorityIndicators = seniorityIndicators;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public String getAnalysisJustification() {
        return analysisJustification;
    }

    public void setAnalysisJustification(String analysisJustification) {
        this.analysisJustification = analysisJustification;
    }

    @Override
    public String toString() {
        return "ProfileClassification{" +
                "sector='" + sector + '\'' +
                ", mainRole='" + mainRole + '\'' +
                ", level='" + level + '\'' +
                ", yearsExperienceAccurate=" + yearsExperienceAccurate +
                ", confidence=" + confidence +
                '}';
    }
}
