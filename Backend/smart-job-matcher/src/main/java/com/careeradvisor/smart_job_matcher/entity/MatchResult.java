package com.careeradvisor.smart_job_matcher.entity;
import java.util.List;

public class MatchResult {

    private String title;
    private int match;
    private List<String> missingSkills;

    public MatchResult(String title, int match, List<String> missingSkills) {
        this.title = title;
        this.match = match;
        this.missingSkills = missingSkills;
    }

    public String getTitle() { return title; }
    public int getMatch() { return match; }
    public List<String> getMissingSkills() { return missingSkills; }
}
