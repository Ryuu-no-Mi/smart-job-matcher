package com.careeradvisor.smart_job_matcher.service;

import com.careeradvisor.smart_job_matcher.entity.CandidateProfile;
import com.careeradvisor.smart_job_matcher.entity.JobOffer;
import com.careeradvisor.smart_job_matcher.entity.MatchResult;
import com.careeradvisor.smart_job_matcher.exception.BadRequestException;
import com.careeradvisor.smart_job_matcher.exception.FileProcessingException;
import com.careeradvisor.smart_job_matcher.repository.JobOfferRepository;
import jakarta.annotation.PostConstruct;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
public class MatchService {

    private static final Logger logger = LoggerFactory.getLogger(MatchService.class);

    private final Set<String> knownSkills = new HashSet<>();

    private final JobOfferRepository jobOfferRepository;
    private final CandidateProfileService candidateProfileService;
    private final RecommendationService recommendationService;

    public MatchService(JobOfferRepository jobOfferRepository,
                        CandidateProfileService candidateProfileService,
                        RecommendationService recommendationService) {
        this.jobOfferRepository = jobOfferRepository;
        this.candidateProfileService = candidateProfileService;
        this.recommendationService = recommendationService;
    }

    @PostConstruct
    public void initKnownSkills() {
        for (JobOffer offer : jobOfferRepository.findAll()) {
            knownSkills.addAll(offer.getSkills());
        }
        logger.debug("Initialized {} known skills from {} offers",
                knownSkills.size(), jobOfferRepository.findAll().size());
    }

    public List<MatchResult> analyze(List<String> skills) {
        List<String> normalized = skills.stream().map(String::toLowerCase).toList();
        CandidateProfile profile = candidateProfileService.buildProfile(normalized, "");
        return computeMatches(normalized, profile);
    }

    public List<MatchResult> analyzeText(String text) {
        List<String> skills = extractSkills(text);
        CandidateProfile profile = candidateProfileService.buildProfile(skills, text);
        return computeMatches(skills, profile);
    }

    public List<MatchResult> analyzePDF(MultipartFile file) {
        String text = extractTextFromPDF(file);
        logger.debug("Extracted {} chars from PDF '{}'", text.length(), file.getOriginalFilename());
        List<String> skills = extractSkills(text);
        CandidateProfile profile = candidateProfileService.buildProfile(skills, text);
        return computeMatches(skills, profile);
    }

    private List<MatchResult> computeMatches(List<String> candidateSkills, CandidateProfile profile) {
        List<JobOffer> filtered = filterOffers(profile);
        List<MatchResult> results = new ArrayList<>();

        for (JobOffer offer : filtered) {
            int matchCount = 0;
            List<String> missing = new ArrayList<>();

            for (String skill : offer.getSkills()) {
                if (candidateSkills.contains(skill)) {
                    matchCount++;
                } else {
                    missing.add(skill);
                }
            }

            int percentage = offer.getSkills().isEmpty()
                    ? 0
                    : (int) ((matchCount * 100.0) / offer.getSkills().size());

            results.add(new MatchResult(
                    offer.getTitle(),
                    offer.getLevel(),
                    percentage,
                    missing,
                    profile.getLevel(),
                    recommendationService.generateRecommendations(missing),
                    recommendationService.generateImprovementPlan(missing)
            ));
        }

        results.sort((a, b) -> b.getMatch() - a.getMatch());
        return results.stream().limit(5).toList();
    }

    private List<JobOffer> filterOffers(CandidateProfile profile) {
        List<String> allowedLevels = getAllowedLevels(profile.getLevel());

        List<JobOffer> bySector = jobOfferRepository.findBySector(profile.getSector());
        if (bySector.isEmpty()) {
            bySector = jobOfferRepository.findAll();
        }

        // Narrow by role within sector first; fall back to sector-only if not enough results
        List<JobOffer> byRoleAndLevel = bySector.stream()
                .filter(o -> o.getRole().equalsIgnoreCase(profile.getRole()))
                .filter(o -> allowedLevels.contains(o.getLevel()))
                .toList();

        if (byRoleAndLevel.size() >= 2) {
            return byRoleAndLevel;
        }

        return bySector.stream()
                .filter(o -> allowedLevels.contains(o.getLevel()))
                .toList();
    }

    private List<String> getAllowedLevels(String level) {
        return switch (level) {
            case "junior" -> List.of("junior", "mid");
            case "senior" -> List.of("mid", "senior");
            default -> List.of("junior", "mid", "senior");
        };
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

    public String extractTextFromPDF(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("The PDF file is empty or null");
        }
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            if (text == null || text.isBlank()) {
                throw new FileProcessingException("The PDF file does not contain any extractable text");
            }
            return text;
        } catch (IOException e) {
            throw new FileProcessingException("Error reading PDF: " + e.getMessage());
        }
    }
}