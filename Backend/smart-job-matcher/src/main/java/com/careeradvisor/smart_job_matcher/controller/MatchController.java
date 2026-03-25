package com.careeradvisor.smart_job_matcher.controller;

import com.careeradvisor.smart_job_matcher.dto.CVTextRequestDTO;
import com.careeradvisor.smart_job_matcher.entity.CVRequest;
import com.careeradvisor.smart_job_matcher.entity.MatchResult;
import com.careeradvisor.smart_job_matcher.exception.BadRequestException;
import com.careeradvisor.smart_job_matcher.service.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    public ResponseEntity<List<MatchResult>> analyze(@RequestBody CVRequest request) {

        if (request.getSkills() == null || request.getSkills().isEmpty()) {
            throw new BadRequestException("Skills cannot be empty");
        }

        return ResponseEntity.ok(matchService.analyze(request.getSkills()));
    }

    @PostMapping("/analyze-text")
    public ResponseEntity<List<MatchResult>> analyzeText(@RequestBody CVTextRequestDTO request) {

        List<String> skills = matchService.extractSkills(request.getText());

        if (request.getText() == null || request.getText().trim().isEmpty()) {
            throw new BadRequestException("Text cannot be empty");
        }

        return ResponseEntity.ok(matchService.analyze(skills));
    }

    @PostMapping("/analyze-pdf")
    public ResponseEntity<List<MatchResult>> analyzePDF(@RequestParam("file") MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("PDF file is empty or null");
        }

        return ResponseEntity.ok(matchService.analyzePDF(file));
    }
}