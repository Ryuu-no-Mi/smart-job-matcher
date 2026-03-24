package com.careeradvisor.smart_job_matcher.service;
import com.careeradvisor.smart_job_matcher.entity.JobOffer;
import com.careeradvisor.smart_job_matcher.entity.MatchResult;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MatchService {

    private final List<String> knownSkills = List.of(
            "java", "spring", "sql", "docker",
            "react", "javascript", "css",
            "html", "git", "aws"
    );

    private final List<JobOffer> offers = List.of(
            new JobOffer("Backend Developer", List.of("java", "spring", "sql", "docker")),
            new JobOffer("Frontend Developer", List.of("react", "javascript", "css")),
            new JobOffer("Fullstack Developer", List.of("java", "spring", "react", "javascript"))
    );

    public List<MatchResult> analyze(List<String> skills) {

        List<String> normalized = skills.stream()
                .map(String::toLowerCase)
                .toList();

        List<MatchResult> results = new ArrayList<>();

        for (JobOffer offer : offers) {
            int matchCount = 0;
            List<String> missing = new ArrayList<>();

            for (String skill : offer.getSkills()) {
                if (normalized.contains(skill)) {
                    matchCount++;
                } else {
                    missing.add(skill);
                }
            }

            int percentage = (int) ((matchCount * 100.0) / offer.getSkills().size());

            results.add(new MatchResult(
                    offer.getTitle(),
                    percentage,
                    missing
            ));
        }

        // ordenar por match descendente
        results.sort((a, b) -> b.getMatch() - a.getMatch());

        // devolver top 5
        return results.stream().limit(5).toList();
    }


    public List<String> extractSkills(String text) {

        String lowerText = text.toLowerCase();

        List<String> detected = new ArrayList<>();

        for (String skill : knownSkills) {
            if (lowerText.contains(skill)) {
                detected.add(skill);
            }
        }

        return detected;
    }
}