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
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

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
        try {
            logger.info("[ANALYZE_PDF_START] Iniciando análisis de PDF: {}", file.getOriginalFilename());
            
            String text = extractTextFromPDF(file);
            logger.debug("Extracted {} chars from PDF '{}'", text.length(), file.getOriginalFilename());
            System.out.println("Extracted text: " + text);
            
            logger.info("[EXTRACT_SKILLS_START] Extrayendo skills...");
            List<String> skills = extractSkills(text);
            logger.info("[EXTRACT_SKILLS_DONE] Se extrajeron {} skills", skills.size());
            
            logger.info("[BUILD_PROFILE_START] Construyendo perfil del candidato...");
            CandidateProfile profile = candidateProfileService.buildProfile(skills, text);
            logger.info("[BUILD_PROFILE_DONE] Perfil: role={}, sector={}", profile.getRole(), profile.getSector());
            System.out.println(profile.getRole());
            System.out.println(profile.getSector());
            
            logger.info("[COMPUTE_MATCHES_START] Computando matches...");
            List<MatchResult> results = computeMatches(skills, profile);
            logger.info("[COMPUTE_MATCHES_DONE] Se generaron {} resultados", results.size());
            
            logger.info("[ANALYZE_PDF_SUCCESS] Análisis completado exitosamente");
            return results;
            
        } catch (Exception e) {
            logger.error("[ANALYZE_PDF_ERROR] Error durante análisis: {}", e.getMessage(), e);
            throw e;
        }
    }

    private List<MatchResult> computeMatches(List<String> candidateSkills, CandidateProfile profile) {
        logger.info("[COMPUTE_MATCHES] Filtrando ofertas para sector: {}, rol: {}", profile.getSector(), profile.getRole());
        List<JobOffer> filtered = filterOffers(profile);
        logger.info("[COMPUTE_MATCHES] Se encontraron {} ofertas después de filtrar", filtered.size());
        
        List<MatchResult> results = new ArrayList<>();

        // Normalizar skills del candidato para comparación
        Set<String> normalizedCandidateSkills = new HashSet<>();
        for (String skill : candidateSkills) {
            normalizedCandidateSkills.add(normalizeText(skill));
        }

        for (JobOffer offer : filtered) {
            logger.debug("[COMPUTE_MATCHES_OFFER] Procesando oferta: {}", offer.getTitle());
            
            int matchCount = 0;
            List<String> missing = new ArrayList<>();

            for (String skill : offer.getSkills()) {
                String normalizedSkill = normalizeText(skill);
                if (normalizedCandidateSkills.contains(normalizedSkill)) {
                    matchCount++;
                } else {
                    missing.add(skill);
                }
            }

            int percentage = offer.getSkills().isEmpty()
                    ? 0
                    : (int) ((matchCount * 100.0) / offer.getSkills().size());

            logger.info("[COMPUTE_MATCHES_RECOMMENDATIONS_START] Generando recomendaciones para: {} (missing: {})", 
                    offer.getTitle(), missing.size());
            
            List<String> recommendations = recommendationService.generateRecommendations(missing, profile.getRole(), 
                    profile.getSector(), profile.getLevel(), profile.getYearsExperience());
            
            logger.info("[COMPUTE_MATCHES_RECOMMENDATIONS_DONE] Se generaron {} recomendaciones", recommendations.size());
            logger.info("[COMPUTE_MATCHES_PLAN_START] Generando plan de mejora...");
            
            List<String> improvementPlan = recommendationService.generateImprovementPlan(missing, profile.getRole(), 
                    profile.getSector(), profile.getLevel());
            
            logger.info("[COMPUTE_MATCHES_PLAN_DONE] Plan generado con {} pasos", improvementPlan.size());

            results.add(new MatchResult(
                    offer.getTitle(),
                    offer.getLevel(),
                    percentage,
                    missing,
                    profile.getLevel(),
                    recommendations,
                    improvementPlan
            ));
        }

        results.sort((a, b) -> b.getMatch() - a.getMatch());
        return results.stream().limit(5).toList();
    }

    private List<JobOffer> filterOffers(CandidateProfile profile) {
        List<String> allowedLevels = getAllowedLevels(profile.getLevel());

        // Intentar filtrar por sector detectado
        String sector = profile.getSector();
        List<JobOffer> bySector = jobOfferRepository.findBySector(sector);
        
        // Si no hay ofertas del sector, intentar mapear a un sector similar
        if (bySector.isEmpty()) {
            logger.info("[FILTER_OFFERS] No hay ofertas para sector: {}, intentando mapeo...", sector);
            String mappedSector = mapSectorToSystem(sector);
            if (!mappedSector.equals(sector)) {
                logger.info("[FILTER_OFFERS] Sector mapeado: {} -> {}", sector, mappedSector);
                bySector = jobOfferRepository.findBySector(mappedSector);
            }
        }
        
        // Si aun así no hay ofertas, devolver lista vacía
        if (bySector.isEmpty()) {
            logger.info("[FILTER_OFFERS] No hay ofertas para sector: {} (ni mapeado)", sector);
            return new ArrayList<>();
        }

        // Dentro del sector, ver si hay con rol y nivel específicos
        List<JobOffer> byRoleAndLevel = bySector.stream()
                .filter(o -> o.getRole().equalsIgnoreCase(profile.getRole()))
                .filter(o -> allowedLevels.contains(o.getLevel()))
                .toList();

        if (byRoleAndLevel.size() >= 2) {
            return byRoleAndLevel;
        }

        // Si no hay 2+ con rol específico, devolver del sector pero filtrando por nivel
        return bySector.stream()
                .filter(o -> allowedLevels.contains(o.getLevel()))
                .toList();
    }

    /**
     * Mapea sectores detectados por IA a sectores disponibles en el sistema
     */
    private String mapSectorToSystem(String aiSector) {
        if (aiSector == null || aiSector.isEmpty()) {
            return aiSector;
        }
        
        String normalized = aiSector.toLowerCase();
        
        // Mapping de sectores
        if (normalized.contains("renewable") || normalized.contains("energía") 
                || normalized.contains("energia") || normalized.contains("solar")
                || normalized.contains("fotovoltaica") || normalized.contains("energetic")) {
            return "Industria";
        }
        
        if (normalized.contains("tech") || normalized.contains("software") 
                || normalized.contains("desarrollo") || normalized.contains("aplicaciones")
                || normalized.contains("programación") || normalized.contains("it")) {
            return "IT";
        }
        
        if (normalized.contains("data") || normalized.contains("análisis") 
                || normalized.contains("analisis") || normalized.contains("business")) {
            return "Data";
        }
        
        if (normalized.contains("hospital") || normalized.contains("medical") 
                || normalized.contains("salud") || normalized.contains("health")
                || normalized.contains("enferm")) {
            return "Sanidad";
        }
        
        if (normalized.contains("construcción") || normalized.contains("construccion")
                || normalized.contains("building") || normalized.contains("industri")
                || normalized.contains("manufactur") || normalized.contains("técnic")) {
            return "Industria";
        }
        
        if (normalized.contains("marketing") || normalized.contains("publicidad")
                || normalized.contains("digital") || normalized.contains("advertising")) {
            return "Marketing";
        }
        
        if (normalized.contains("hotel") || normalized.contains("restaur")
                || normalized.contains("catering") || normalized.contains("food")) {
            return "Hostelería";
        }
        
        // Por defecto devolver el mismo sector
        return aiSector;
    }

    private List<String> getAllowedLevels(String level) {
        return switch (level) {
            case "junior" -> List.of("junior", "mid");
            case "senior" -> List.of("mid", "senior");
            default -> List.of("junior", "mid", "senior");
        };
    }

    public List<String> extractSkills(String text) {
        String normalizedText = normalizeText(text);
        Set<String> detected = new LinkedHashSet<>(); // Evitar duplicados, mantener orden
        
        for (String skill : knownSkills) {
            String normalizedSkill = normalizeText(skill);
            
            // Usar regex con límites de palabra para mayor precisión
            // Evita falsos positivos como "java" dentro de "javascript"
            Pattern pattern = Pattern.compile(
                "\\b" + Pattern.quote(normalizedSkill) + "\\b",
                Pattern.CASE_INSENSITIVE
            );
            
            if (pattern.matcher(normalizedText).find()) {
                detected.add(skill); // Guardar la skill original (con tildes)
                logger.debug("Detected skill: {}", skill);
            }
        }
        
        logger.info("Extracted {} skills from text", detected.size());
        return new ArrayList<>(detected);
    }

    /**
     * Normaliza texto: quita tíldes, convierte a minúsculas
     * Ejemplo: "Instalación de Redes" → "instalacion de redes"
     */
    private String normalizeText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        // Descomponer Unicode (ácento separado de letra) y quitar acentos
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        return decomposed
                .replaceAll("\\p{M}", "") // Quitar diacríticos (acentos)
                .toLowerCase()
                .trim();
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