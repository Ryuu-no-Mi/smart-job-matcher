package com.careeradvisor.smart_job_matcher.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RecommendationService {

    private final OllamaRecommendationService ollamaRecommendationService;
    private static final Map<String, String> SKILL_RECOMMENDATIONS = buildRecommendationsMap();

    public RecommendationService(OllamaRecommendationService ollamaRecommendationService) {
        this.ollamaRecommendationService = ollamaRecommendationService;
    }

    private static Map<String, String> buildRecommendationsMap() {
        Map<String, String> map = new HashMap<>();

        // IT - Backend
        map.put("java", "Refuerza tus conocimientos en Java: practica algoritmos, colecciones y programación orientada a objetos");
        map.put("spring", "Aprende Spring Boot para desarrollar APIs RESTful robustas y escalables");
        map.put("sql", "Profundiza en SQL: consultas avanzadas, joins, índices y optimización de queries");
        map.put("git", "Domina Git: ramas (branching), pull requests y flujos de trabajo colaborativos");
        map.put("rest", "Estudia el diseño de APIs REST: convenciones, versionado, códigos HTTP y buenas prácticas");
        map.put("docker", "Aprende Docker para crear entornos reproducibles y simplificar el despliegue de aplicaciones");
        map.put("microservices", "Explora arquitecturas de microservicios con Spring Cloud y patrones como API Gateway y Circuit Breaker");
        map.put("ci/cd", "Implementa pipelines CI/CD con GitHub Actions o Jenkins para automatizar pruebas y despliegues");
        map.put("kubernetes", "Aprende Kubernetes para la orquestación de contenedores en entornos de producción");
        map.put("aws", "Obtén conocimientos de AWS: EC2, S3, RDS, Lambda y servicios cloud esenciales");
        map.put("architecture", "Estudia patrones de arquitectura: SOLID, arquitectura hexagonal, DDD y Clean Architecture");

        // IT - Frontend
        map.put("html", "Refuerza HTML semántico, accesibilidad (WCAG) y las últimas especificaciones HTML5");
        map.put("css", "Profundiza en CSS moderno: Flexbox, Grid, variables CSS, animaciones y diseño responsive");
        map.put("javascript", "Domina JavaScript ES6+: asincronía, promesas, async/await, closures y el DOM");
        map.put("react", "Aprende React: hooks (useState, useEffect), Context API y gestión de estado con Redux o Zustand");
        map.put("typescript", "Adopta TypeScript para añadir tipado estático y mejorar la mantenibilidad del código frontend");
        map.put("api", "Practica el consumo e integración de APIs REST y GraphQL desde aplicaciones frontend");
        map.put("performance", "Optimiza el rendimiento web: lazy loading, code splitting, caché y métricas Lighthouse");
        map.put("testing", "Aprende testing: JUnit y Mockito para backend, Jest y Testing Library para frontend, y practica TDD");

        // IT - DevOps
        map.put("linux", "Domina Linux: comandos básicos, scripting Bash, gestión de procesos y administración del sistema");
        map.put("terraform", "Aprende Terraform para gestionar infraestructura como código (IaC) de forma reproducible");
        map.put("monitoring", "Implementa monitorización con Prometheus y Grafana, o el stack ELK para logs y alertas");

        // Data
        map.put("excel", "Profundiza en Excel avanzado: tablas dinámicas, fórmulas complejas, Power Query y macros VBA");
        map.put("python", "Aprende Python para análisis de datos con pandas, numpy y visualización con matplotlib/seaborn");
        map.put("power bi", "Explora Power BI para crear dashboards interactivos, informes y visualizaciones de datos de negocio");
        map.put("visualization", "Estudia principios de visualización de datos y herramientas como Tableau, Power BI o D3.js");
        map.put("machine learning", "Inicia tu camino en Machine Learning: regresión, clasificación, clustering con scikit-learn");
        map.put("statistics", "Refuerza estadística aplicada: distribuciones, pruebas de hipótesis, regresión y análisis exploratorio");
        map.put("big data", "Explora tecnologías de Big Data: Hadoop, Spark y procesamiento de datos a gran escala");
        map.put("data analysis", "Practica análisis de datos con datasets reales en Kaggle y construye insights accionables");

        // Hostelería
        map.put("atencion al cliente", "Desarrolla habilidades de atención al cliente: comunicación, empatía y resolución de problemas");
        map.put("toma de pedidos", "Practica la gestión eficiente de pedidos en entornos de alta demanda con sistemas TPV");
        map.put("limpieza", "Aplica protocolos de higiene y limpieza según normativa APPCC del sector de hostelería");
        map.put("caja", "Aprende la gestión de caja, manejo de sistemas TPV y cuadre de cierre diario");
        map.put("gestion de sala", "Desarrolla habilidades de organización de sala, flujo de servicio y coordinación con cocina");
        map.put("resolucion de incidencias", "Practica técnicas de resolución de conflictos y gestión profesional de reclamaciones");
        map.put("organizacion de turnos", "Aprende gestión de equipos, planificación de horarios y optimización de recursos humanos");
        map.put("formacion de equipo", "Desarrolla habilidades de liderazgo, formación de personal y gestión del desempeño");

        // Industria
        map.put("instalaciones electricas", "Profundiza en instalaciones eléctricas según el Reglamento Electrotécnico de Baja Tensión (REBT)");
        map.put("cableado", "Aprende técnicas avanzadas de cableado estructurado, conexionado y etiquetado profesional");
        map.put("cuadros electricos", "Estudia el diseño, montaje y mantenimiento preventivo y correctivo de cuadros eléctricos");
        map.put("diagnostico de averias", "Practica metodologías de diagnóstico y resolución sistemática de averías eléctricas");
        map.put("automatismos", "Aprende automatismos industriales: contactores, relés, temporizadores y circuitos de mando");
        map.put("plc", "Estudia programación de PLCs: lenguajes ladder, FBD y Structured Text con Siemens o Allen Bradley");
        map.put("normativa electrica", "Domina la normativa eléctrica vigente: REBT, instrucciones técnicas complementarias (ITC) y seguridad");

        // Sanidad
        map.put("cuidados basicos", "Actualiza tus conocimientos en cuidados básicos de enfermería siguiendo protocolos clínicos actuales");
        map.put("inyecciones", "Practica técnicas de administración de medicamentos y manejo de material clínico estéril");
        map.put("historial clinico", "Aprende a documentar historiales clínicos en sistemas HIS y cumplir con normativa de protección de datos");
        map.put("urgencias", "Forma tu capacidad de respuesta en urgencias: triaje, RCP y protocolos de emergencia");
        map.put("hospitalizacion", "Desarrolla habilidades en cuidados de hospitalización: educación al paciente y coordinación interdisciplinar");
        map.put("tratamientos", "Amplía tu conocimiento en administración de tratamientos: farmacología básica y vías de administración");
        map.put("coordinacion", "Mejora tus habilidades de coordinación de equipos sanitarios y gestión de recursos");
        map.put("gestion de equipo", "Desarrolla competencias de liderazgo y gestión de equipos en entornos sanitarios");
        map.put("protocolos", "Actualízate en protocolos clínicos, guías de práctica clínica (GPC) y seguridad del paciente");

        // Marketing
        map.put("redes sociales", "Domina la gestión de redes sociales: creación de contenido, calendario editorial y comunidad");
        map.put("contenido", "Aprende marketing de contenidos: copywriting, storytelling y estrategia de contenidos SEO");
        map.put("seo", "Profundiza en SEO: investigación de palabras clave, On-Page, Off-Page, Core Web Vitals y Google Search Console");
        map.put("sem", "Aprende SEM y Google Ads: campañas de búsqueda, display, remarketing y optimización de CPC");
        map.put("analytics", "Domina Google Analytics 4 y herramientas de análisis para tomar decisiones basadas en datos");
        map.put("email marketing", "Aprende email marketing: segmentación, automatización de flujos y métricas (open rate, CTR)");
        map.put("estrategia digital", "Desarrolla estrategias digitales integrales: funnel de conversión, omnicanalidad y KPIs de negocio");
        map.put("branding", "Profundiza en branding: identidad de marca, brand voice, posicionamiento y gestión de reputación");
        map.put("funnels", "Aprende a diseñar y optimizar embudos de conversión con herramientas como HubSpot o ClickFunnels");
        map.put("growth", "Explora Growth Hacking: experimentación rápida, métricas AARRR y estrategias de adquisición y retención");

        return Collections.unmodifiableMap(map);
    }

    public List<String> generateRecommendations(List<String> missingSkills) {
        if (missingSkills.isEmpty()) {
            return List.of("¡Excelente! Tu perfil coincide con todos los requisitos de esta oferta.");
        }
        List<String> recommendations = new ArrayList<>();
        for (String skill : missingSkills) {
            String tip = SKILL_RECOMMENDATIONS.getOrDefault(
                    skill,
                    "Practica con " + skill + " mediante proyectos reales y tutoriales en línea"
            );
            recommendations.add(tip);
        }
        return recommendations;
    }

    public List<String> generateRecommendations(List<String> missingSkills, String mainRole, String sector,
                                                 String level, int yearsExperience) {
        return ollamaRecommendationService.generateRecommendations(
                missingSkills, mainRole, sector, level, yearsExperience
        );
    }

    public List<String> generateImprovementPlan(List<String> missingSkills) {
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

    public List<String> generateImprovementPlan(List<String> missingSkills, String mainRole, String sector, String level) {
        return ollamaRecommendationService.generateImprovementPlan(missingSkills, mainRole, sector, level);
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
