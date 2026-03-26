package com.careeradvisor.smart_job_matcher.service;

import com.careeradvisor.smart_job_matcher.entity.CandidateProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CandidateProfileService {

    private static final Logger logger = LoggerFactory.getLogger(CandidateProfileService.class);

    private static final Pattern YEARS_PATTERN = Pattern.compile(
            "(\\d+)\\s*\\+?\\s*(years?|años?)\\s*(?:of\\s+)?(?:experience|experiencia)?",
            Pattern.CASE_INSENSITIVE
    );

    private static final Map<String, List<String>> ROLE_SKILLS = buildRoleSkillsMap();
    private static final Map<String, String> ROLE_TO_SECTOR = buildRoleToSectorMap();

    private static Map<String, List<String>> buildRoleSkillsMap() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        map.put("backend", List.of(
                "java", "spring", "sql", "git", "rest", "docker",
                "microservices", "ci/cd", "kubernetes", "aws", "architecture"
        ));
        map.put("frontend", List.of(
                "html", "css", "javascript", "git", "react",
                "typescript", "api", "performance", "testing"
        ));
        map.put("fullstack", List.of(
                "java", "spring", "react", "html", "css",
                "javascript", "sql", "docker", "aws", "api"
        ));
        map.put("devops", List.of(
                "linux", "git", "docker", "kubernetes", "ci/cd",
                "aws", "terraform", "monitoring"
        ));
        map.put("analysis", List.of(
                "excel", "sql", "data analysis", "python", "power bi",
                "visualization", "machine learning", "statistics", "big data"
        ));
        map.put("sala", List.of(
                "atencion al cliente", "toma de pedidos", "limpieza",
                "caja", "gestion de sala", "resolucion de incidencias",
                "organizacion de turnos", "formacion de equipo"
        ));
        map.put("tecnico", List.of(
                "instalaciones electricas", "cableado", "cuadros electricos",
                "diagnostico de averias", "automatismos", "plc", "normativa electrica"
        ));
        map.put("asistencial", List.of(
                "cuidados basicos", "inyecciones", "historial clinico",
                "urgencias", "hospitalizacion", "tratamientos",
                "coordinacion", "gestion de equipo", "protocolos"
        ));
        map.put("digital", List.of(
                "redes sociales", "contenido", "seo", "sem", "analytics",
                "email marketing", "estrategia digital", "branding", "funnels", "growth"
        ));
        return Collections.unmodifiableMap(map);
    }

    private static Map<String, String> buildRoleToSectorMap() {
        Map<String, String> map = new HashMap<>();
        map.put("backend", "IT");
        map.put("frontend", "IT");
        map.put("fullstack", "IT");
        map.put("devops", "IT");
        map.put("analysis", "Data");
        map.put("sala", "Hostelería");
        map.put("tecnico", "Industria");
        map.put("asistencial", "Sanidad");
        map.put("gestion", "Sanidad");
        map.put("digital", "Marketing");
        map.put("estrategia", "Marketing");
        return Collections.unmodifiableMap(map);
    }

    public CandidateProfile buildProfile(List<String> skills, String cvText) {
        String role = inferRole(skills);
        String sector = inferSector(role);
        int years = extractYearsExperience(cvText);
        String level = calculateLevel(years, skills.size());
        logger.debug("Built profile: role={}, sector={}, years={}, level={}, skills={}",
                role, sector, years, level, skills.size());
        return new CandidateProfile(skills, role, sector, years, level);
    }

    public String inferRole(List<String> skills) {
        String bestRole = "backend";
        long bestScore = 0;

        for (Map.Entry<String, List<String>> entry : ROLE_SKILLS.entrySet()) {
            long score = skills.stream()
                    .filter(s -> entry.getValue().contains(s))
                    .count();
            if (score > bestScore) {
                bestScore = score;
                bestRole = entry.getKey();
            }
        }

        return bestRole;
    }

    public String inferSector(String role) {
        return ROLE_TO_SECTOR.getOrDefault(role, "IT");
    }

    public int extractYearsExperience(String cvText) {
        if (cvText == null || cvText.isBlank()) {
            return -1;
        }
        Matcher matcher = YEARS_PATTERN.matcher(cvText);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    public String calculateLevel(int years, int skillCount) {
        if (years >= 0) {
            if (years >= 5) return "senior";
            if (years >= 2) return "mid";
            return "junior";
        }
        // Fallback: use skill count
        if (skillCount >= 8) return "senior";
        if (skillCount >= 4) return "mid";
        return "junior";
    }
}
