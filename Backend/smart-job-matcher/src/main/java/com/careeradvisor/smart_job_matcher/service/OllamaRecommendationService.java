package com.careeradvisor.smart_job_matcher.service;

import com.careeradvisor.smart_job_matcher.util.OllamaHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OllamaRecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(OllamaRecommendationService.class);

    private final OllamaHttpClient ollamaHttpClient;
    private final OllamaPromptBuilder promptBuilder;

    public OllamaRecommendationService(OllamaHttpClient ollamaHttpClient, OllamaPromptBuilder promptBuilder) {
        this.ollamaHttpClient = ollamaHttpClient;
        this.promptBuilder = promptBuilder;
    }

    public List<String> generateRecommendations(List<String> missingSkills, String mainRole, String sector,
                                                 String level, int yearsExperience) {
        if (missingSkills.isEmpty()) {
            return List.of("¡Excelente! Tu perfil coincide con todos los requisitos de esta oferta.");
        }

        try {
            if (!ollamaHttpClient.isOllamaAvailable()) {
                logger.warn("[OLLAMA_RECOMMENDATION] Ollama no disponible, usando recomendaciones por defecto");
                return generateDefaultRecommendations(missingSkills);
            }

            List<String> recommendations = new ArrayList<>();
            for (String skill : missingSkills) {
                String prompt = promptBuilder.buildRecommendationPrompt(
                        skill,
                        mainRole,
                        sector,
                        level,
                        yearsExperience,
                        missingSkills
                );
                var response = ollamaHttpClient.callOllama(prompt, 3);
                String recommendation = response
                        .map(r -> parseRecommendationResponse(r.getResponse(), skill))
                        .orElse("Practica con " + capitalize(skill) + " mediante proyectos reales y tutoriales en línea");
                recommendations.add(recommendation);
            }

            logger.info("[OLLAMA_RECOMMENDATION] Se generaron {} recomendaciones contextuales con IA", recommendations.size());
            return recommendations;

        } catch (Exception e) {
            logger.error("[OLLAMA_RECOMMENDATION_ERROR] Error generando recomendaciones con IA: {}", e.getMessage(), e);
            return generateDefaultRecommendations(missingSkills);
        }
    }

    public List<String> generateImprovementPlan(List<String> missingSkills, String mainRole, String sector, String level) {
        if (missingSkills.isEmpty()) {
            return List.of("¡Tu perfil ya coincide perfectamente con los requisitos de esta oferta!");
        }

        try {
            if (!ollamaHttpClient.isOllamaAvailable()) {
                logger.warn("[OLLAMA_PLAN] Ollama no disponible, usando plan por defecto");
                return generateDefaultPlan(missingSkills);
            }

            String prompt = promptBuilder.buildImprovementPlanPrompt(
                    missingSkills,
                    mainRole,
                    sector,
                    level
            );

            var response = ollamaHttpClient.callOllama(prompt, 3);
            List<String> plan = response
                    .map(r -> parsePlanResponse(r.getResponse()))
                    .orElseGet(() -> generateDefaultPlan(missingSkills));

            logger.info("[OLLAMA_PLAN] Se generó plan de mejora con IA para {} habilidades", missingSkills.size());
            return plan;

        } catch (Exception e) {
            logger.error("[OLLAMA_PLAN_ERROR] Error generando plan con IA: {}", e.getMessage(), e);
            return generateDefaultPlan(missingSkills);
        }
    }

    private String parseRecommendationResponse(String response, String skill) {
        if (response == null || response.trim().isEmpty()) {
            return "Practica con " + capitalize(skill) + " mediante proyectos reales y tutoriales en línea";
        }

        // Limpia la respuesta de marcas de código markdown
        String cleaned = response
                .replaceAll("(?i)```json", "")
                .replaceAll("(?i)```", "")
                .replaceAll("\"", "")
                .trim();

        // Si la respuesta es muy corta o parece ser un error, usa default
        if (cleaned.length() < 20) {
            return "Practica con " + capitalize(skill) + " mediante proyectos reales y tutoriales en línea";
        }

        return cleaned;
    }

    private List<String> parsePlanResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return generateDefaultPlan(List.of());
        }

        List<String> plan = new ArrayList<>();
        String cleaned = response
                .replaceAll("(?i)```json", "")
                .replaceAll("(?i)```", "")
                .replaceAll("\"", "")
                .trim();

        // Divide por saltos de línea y filtra líneas vacías
        String[] lines = cleaned.split("\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("-") && !trimmed.startsWith("*")) {
                // Limpia puntos de lista comunes
                trimmed = trimmed.replaceAll("^[\\d+\\.\\-*\\s]+", "").trim();
                if (!trimmed.isEmpty()) {
                    plan.add(trimmed);
                }
            } else if (trimmed.startsWith("-") || trimmed.startsWith("*")) {
                trimmed = trimmed.substring(1).trim();
                if (!trimmed.isEmpty()) {
                    plan.add(trimmed);
                }
            }
        }

        return plan.isEmpty() ? generateDefaultPlan(List.of()) : plan;
    }

    private List<String> generateDefaultRecommendations(List<String> missingSkills) {
        return missingSkills.stream()
                .map(skill -> "Practica con " + capitalize(skill) + " mediante proyectos reales y tutoriales en línea")
                .collect(Collectors.toList());
    }

    private List<String> generateDefaultPlan(List<String> missingSkills) {
        if (missingSkills.isEmpty()) {
            return List.of("¡Tu perfil ya coincide perfectamente con los requisitos de esta oferta!");
        }

        List<String> plan = new ArrayList<>();
        int week = 1;

        if (missingSkills.size() <= 2) {
            for (String skill : missingSkills) {
                plan.add("Semana " + week + "-" + (week + 1) + ": Aprende " + capitalize(skill));
                week += 2;
            }
            plan.add("Semana " + week + ": Proyecto práctico integrando lo aprendido");

        } else if (missingSkills.size() <= 5) {
            for (String skill : missingSkills) {
                plan.add("Semana " + week + ": Aprende " + capitalize(skill));
                week++;
            }
            plan.add("Semana " + week + ": Proyecto integrador con todas las habilidades aprendidas");
            plan.add("Semana " + (week + 1) + ": Publica el proyecto y actualiza tu portfolio");

        } else {
            for (int i = 0; i < missingSkills.size(); i += 2) {
                String entry;
                if (i + 1 < missingSkills.size()) {
                    entry = "Semana " + week + "-" + (week + 1) + ": Aprende "
                            + capitalize(missingSkills.get(i)) + " y " + capitalize(missingSkills.get(i + 1));
                } else {
                    entry = "Semana " + week + "-" + (week + 1) + ": Aprende " + capitalize(missingSkills.get(i));
                }
                plan.add(entry);
                week += 2;
            }
            plan.add("Semana " + week + "-" + (week + 1) + ": Proyecto práctico combinando todas las habilidades");
            plan.add("Semana " + (week + 2) + ": Despliega la aplicación y compártela en GitHub y LinkedIn");
        }

        return plan;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
