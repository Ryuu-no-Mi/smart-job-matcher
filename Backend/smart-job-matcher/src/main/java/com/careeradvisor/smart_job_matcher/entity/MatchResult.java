package com.careeradvisor.smart_job_matcher.entity;
import java.util.List;

public class MatchResult {

    private String title;
    private String level;
    private int match;
    private List<String> missingSkills;

    public MatchResult(String title, String level, int match, List<String> missingSkills) {
        this.title = title;
        this.level = level;
        this.match = match;
        this.missingSkills = missingSkills;
    }

    public String getTitle() { return title; }
    public String getLevel() { return level; }
    public int getMatch() { return match; }
    public List<String> getMissingSkills() { return missingSkills; }
}
