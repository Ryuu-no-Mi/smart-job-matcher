package com.careeradvisor.smart_job_matcher.entity;
import java.util.List;

public class MatchResult {

    private String title;
    private String level;
    private int match;
    private List<String> missingSkills;
    private String userLevel;
    private List<String> recomendations;
    private List<String> improvementPlan;

    public MatchResult(String title, String level, int match, List<String> missingSkills, String userLevel, List<String> recomendations, List<String> improvementPlan) {
        this.title = title;
        this.level = level;
        this.match = match;
        this.missingSkills = missingSkills;
        this.userLevel = userLevel;
        this.recomendations = recomendations;
        this.improvementPlan = improvementPlan;
    }


    public String getTitle() { return title; }
    public String getLevel() { return level; }
    public int getMatch() { return match; }
    public List<String> getMissingSkills() { return missingSkills; }
    public String getUserLevel() { return userLevel; }
    public List<String> getRecomendations() { return recomendations; }
    public List<String> getImprovementPlan() { return improvementPlan; }
}
