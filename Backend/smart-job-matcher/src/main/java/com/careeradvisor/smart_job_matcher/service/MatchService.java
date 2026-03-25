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

    private final List<JobOffer> offers = List.of(

            // BACKEND
            new JobOffer("Backend Developer", "junior", List.of(
                    "java", "spring", "sql", "git", "rest"
            )),
            new JobOffer("Backend Developer", "mid", List.of(
                    "java", "spring", "sql", "docker", "microservices", "ci/cd"
            )),
            new JobOffer("Backend Developer", "senior", List.of(
                    "java", "spring", "sql", "docker", "kubernetes", "aws", "architecture"
            )),

            // FRONTEND
            new JobOffer("Frontend Developer", "junior", List.of(
                    "html", "css", "javascript", "git"
            )),
            new JobOffer("Frontend Developer", "mid", List.of(
                    "react", "javascript", "typescript", "api"
            )),
            new JobOffer("Frontend Developer", "senior", List.of(
                    "react", "typescript", "performance", "testing", "architecture"
            )),

            // FULLSTACK
            new JobOffer("Fullstack Developer", "junior", List.of(
                    "java", "spring", "html", "css"
            )),
            new JobOffer("Fullstack Developer", "mid", List.of(
                    "java", "spring", "react", "sql", "api"
            )),
            new JobOffer("Fullstack Developer", "senior", List.of(
                    "java", "spring", "react", "docker", "aws", "architecture"
            )),

            // DATA
            new JobOffer("Data Analyst", "junior", List.of(
                    "excel", "sql", "data analysis"
            )),
            new JobOffer("Data Analyst", "mid", List.of(
                    "sql", "python", "power bi", "visualization"
            )),
            new JobOffer("Data Analyst", "senior", List.of(
                    "python", "machine learning", "statistics", "big data"
            )),

            // DEVOPS
            new JobOffer("DevOps Engineer", "junior", List.of(
                    "linux", "git", "docker"
            )),
            new JobOffer("DevOps Engineer", "mid", List.of(
                    "docker", "kubernetes", "ci/cd", "aws"
            )),
            new JobOffer("DevOps Engineer", "senior", List.of(
                    "kubernetes", "aws", "terraform", "monitoring"
            )),

            // NO TECH EJEMPLOS
            new JobOffer("Camarero", "junior", List.of(
                    "atencion al cliente", "toma de pedidos", "limpieza"
            )),
            new JobOffer("Camarero", "mid", List.of(
                    "caja", "gestion de sala", "resolucion de incidencias"
            )),
            new JobOffer("Camarero", "senior", List.of(
                    "organizacion de turnos", "formacion de equipo"
            )),

            new JobOffer("Electricista", "junior", List.of(
                    "instalaciones electricas", "cableado"
            )),
            new JobOffer("Electricista", "mid", List.of(
                    "cuadros electricos", "diagnostico de averias"
            )),
            new JobOffer("Electricista", "senior", List.of(
                    "automatismos", "plc", "normativa electrica"
            ))
    );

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
            System.out.println("Analyzing offer: " + offer.getTitle() + " - " + offer.getLevel());
            System.out.println(offer);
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
                    offer.getLevel(),
                    percentage,
                    missing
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

        String text = extractTextFromPDF(file);

        List<String> skills = extractSkills(text);

        return analyze(skills);
    }

}