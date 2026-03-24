package com.careeradvisor.smart_job_matcher.controller;

import com.careeradvisor.smart_job_matcher.dto.CVTextRequestDTO;
import com.careeradvisor.smart_job_matcher.entity.CVRequest;
import com.careeradvisor.smart_job_matcher.entity.MatchResult;
import com.careeradvisor.smart_job_matcher.service.MatchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/analyze")
    public List<MatchResult> analyze(@RequestBody CVRequest request) {
        return matchService.analyze(request.getSkills());
    }

    @PostMapping("/analyze-text")
    public List<MatchResult> analyzeText(@RequestBody CVTextRequestDTO request) {

        List<String> skills = matchService.extractSkills(request.getText());

        return matchService.analyze(skills);
    }
}