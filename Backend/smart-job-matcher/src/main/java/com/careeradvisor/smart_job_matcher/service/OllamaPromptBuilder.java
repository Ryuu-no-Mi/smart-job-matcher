package com.careeradvisor.smart_job_matcher.service;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OllamaPromptBuilder {

    /**
     * Builds a Spanish prompt for CV classification.
     * Analyzes: sector, main role, level, experience, seniority indicators
     */
    public String buildClassificationPrompt(String cvText, List<String> extractedSkills) {
        String skillsStr = String.join(", ", extractedSkills);

        return String.format(
                """
                Analiza el siguiente CV y determina el perfil profesional del candidato.
                
                === TEXTO DEL CV ===
                %s
                
                === SKILLS DETECTADOS ===
                %s
                
                === INSTRUCCIONES ===
                Por favor, analiza el CV y proporciona EXACTAMENTE en este formato JSON:
                {
                  "sector": "SECTOR_ESPECÍFICO (ej: Fintech, Healthcare Tech, Retail, Manufactura, etc.)",
                  "mainRole": "ROL_PRINCIPAL (ej: backend, frontend, data-science, devops, etc.)",
                  "secondaryRoles": ["ROL_2", "ROL_3"],
                  "level": "NIVEL (solo: junior, mid o senior)",
                  "yearsExperienceAccurate": NÚMERO_DE_AÑOS (número entero),
                  "seniorityIndicators": ["INDICADOR_1", "INDICADOR_2"],
                  "confidence": 0.0-1.0,
                  "analysisJustification": "EXPLICACIÓN_BREVE"
                }
                
                === NOTAS ===
                - Analiza responsabilidades, liderazgo y impacto (no solo años)
                - Si hay cambios de carrera, menciona todos los roles
                - Confidence debe reflejar certeza en la clasificación
                - Responde ÚNICAMENTE con el JSON, sin markdown ni explicaciones adicionales.
                """,
                cvText,
                skillsStr
        );
    }

    /**
     * Builds a Spanish prompt for generating contextual recommendation about a missing skill.
     */
    public String buildRecommendationPrompt(String skill, String role, String sector, String level,
                                             int yearsExperience, List<String> missingSkills) {
        return String.format(
                """
                Genera una recomendación personalizada para mejorar en una habilidad técnica.
                
                === CONTEXTO DEL CANDIDATO ===
                - Rol: %s
                - Sector: %s
                - Nivel: %s
                - Años de experiencia: %d
                - Skills faltantes en esta oferta: %s
                
                === HABILIDAD A MEJORAR ===
                %s
                
                === INSTRUCCIONES ===
                Proporciona una recomendación en 3-4 párrafos que cubra:
                1. Por qué esta habilidad es importante para un %s de nivel %s en sector %s
                2. Cómo aprenderla (recursos, enfoque práctico)
                3. Cómo aplicarla en proyectos reales
                4. Roadmap aproximado (4-8 semanas)
                
                Mantén tono profesional pero accesible. Sé específico al contexto del candidato.
                """,
                role,
                sector,
                level,
                yearsExperience,
                String.join(", ", missingSkills),
                skill,
                role,
                level,
                sector
        );
    }

    /**
     * Builds a Spanish prompt for generating an improvement plan based on missing skills.
     */
    public String buildImprovementPlanPrompt(List<String> missingSkills, String role, String sector, String level) {
        return String.format(
                """
                Genera un plan de mejora personalizado para adquirir nuevas habilidades.
                
                === CONTEXTO DEL CANDIDATO ===
                - Rol objetivo: %s
                - Sector: %s
                - Nivel actual: %s
                - Skills a adquirir: %s
                
                === INSTRUCCIONES ===
                Crea un roadmap realista de %d-%d semanas con fases mensuales/semanales.
                
                Para cada phase:
                1. Semana: actividades concretas
                2. Recursos recomendados
                3. Proyecto práctico
                4. Hito de validación
                
                Formato esperado:
                - FASE 1 (Semanas 1-2): [descripción]
                  * Actividades: [detalles]
                  * Recursos: [urls o herramientas]
                  * Proyecto: [descripción]
                
                - FASE 2...
                
                Asegúrate de que sea realista y progresivo (15-20 horas/semana).
                """,
                role,
                sector,
                level,
                String.join(", ", missingSkills),
                (missingSkills.size() <= 2) ? 2 : (missingSkills.size() <= 5) ? 4 : 8,
                (missingSkills.size() <= 2) ? 4 : (missingSkills.size() <= 5) ? 6 : 12
        );
    }
}
