package com.careeradvisor.smart_job_matcher.service;
import com.careeradvisor.smart_job_matcher.entity.JobOffer;
import com.careeradvisor.smart_job_matcher.entity.MatchResult;
import com.careeradvisor.smart_job_matcher.exception.BadRequestException;
import com.careeradvisor.smart_job_matcher.exception.FileProcessingException;
import jakarta.annotation.PostConstruct;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
public class MatchService {

    private final Set<String> knownSkills = new HashSet<>();



    @PostConstruct
    public void initSkills() {
        for (JobOffer offer : offers) {
            System.out.println("Adding skills from offer: " + offer.getTitle() + " - " + offer.getLevel());;
            knownSkills.addAll(offer.getSkills());
        }

        System.out.println(knownSkills);
    }

    public List<MatchResult> analyze(List<String> skills) {
        List<String> normalized = skills.stream()
                .map(String::toLowerCase)
                .toList();

        List<MatchResult> results = new ArrayList<>();

        for (JobOffer offer : offers) {
            //System.out.println("Analyzing offer: " + offer.getTitle() + " - " + offer.getLevel());
            //System.out.println(offer);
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
            String userLevel = calculateUserLevel(percentage);

            results.add(new MatchResult(
                    offer.getTitle(),
                    offer.getLevel(),
                    percentage,
                    missing,
                    userLevel,
                    generateRecommendations(missing)
            ));
        }

        // ordenar por match descendente
        results.sort((a, b) -> b.getMatch() - a.getMatch());

        // devuelve top 5
        return results.stream().limit(5).toList();
    }


    /**
     * Metodo para extraer habilidades de un texto libre (CV)
     * Aquí se hace una búsqueda simple, pero se podría mejorar con NLP o regex
    **/
    public List<String> extractSkills(String text) {

        String lowerText = text.toLowerCase();

        List<String> detected = new ArrayList<>();

        System.out.println("Extracting skills from text. Known skills: " + knownSkills);
        for (String skill : knownSkills) {
            System.out.println("Checking for skill: " + skill);
            if (lowerText.contains(skill)) {
                detected.add(skill);
                System.out.println("Detected skill: " + skill);
            }
//            if (lowerText.matches(".*\\b" + skill + "\\b.*")) {
//                detected.add(skill);
//                System.out.println("Detected skill: " + skill);
//            }
        }

        return detected;
    }

    // Metodo para extraer texto de un PDF usando Apache PDFBox
    public String extractTextFromPDF(MultipartFile file) {
        //Validar que el pdf no este vacio o sea null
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
            throw new FileProcessingException("Error reading PDF");
        }
    }

    // Metodo principal para analizar un CV en formato PDF
    public List<MatchResult> analyzePDF(MultipartFile file) {
        //System.out.println("Analyzing PDF file: " + file.getOriginalFilename());
        String text = extractTextFromPDF(file);

        //System.out.println("Extracted text from PDF: " + text.substring(0, Math.min(500, text.length())) + "...");
        List<String> skills = extractSkills(text);

        return analyze(skills);
    }

    public List<String> generateRecommendations(List<String> skills) {
        // Aquí podrías implementar lógica para generar recomendaciones personalizadas
        // Por ejemplo, recomendar cursos online, certificaciones, o habilidades complementarias
        // Para este ejemplo, simplemente devolveremos algunas recomendaciones genéricas

        List<String> recommendations = new ArrayList<>();

        if (skills.contains("java")) {
            recommendations.add("Consider learning Spring Boot for backend development.");
            recommendations.add("Explore microservices architecture and Docker.");
        }

        if (skills.contains("react")) {
            recommendations.add("Look into learning TypeScript for better frontend development.");
            recommendations.add("Consider learning Next.js for server-side rendering.");
        }

        if (skills.contains("sql")) {
            recommendations.add("Explore NoSQL databases like MongoDB.");
            recommendations.add("Consider learning about database optimization and indexing.");
        }

        if (skills.contains("docker")) {
            recommendations.add("Learn Kubernetes for container orchestration.");
            recommendations.add("Explore CI/CD pipelines with Jenkins or GitHub Actions.");
        }

        recommendations.add("Sigue practicando y construyendo proyectos para mejorar");
        recommendations.add("Formate en las habilidades que te faltan para alcanzar el siguiente nivel");

        return recommendations;
    }

    // Calcula nivel basado en porcentaje de skills
    private String calculateUserLevel(int percentage) {
        if (percentage <= 30) return "junior";
        else if (percentage <= 66) return "mid";
        else return "senior";
    }

}