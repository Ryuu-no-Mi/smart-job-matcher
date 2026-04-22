package com.careeradvisor.smart_job_matcher.repository;

import com.careeradvisor.smart_job_matcher.entity.JobOffer;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JobOfferRepository {
    private final List<JobOffer> offers = List.of(

            // ================= BACKEND =================
            new JobOffer("Backend Developer", "junior", "IT", "backend",
                    List.of("java", "spring", "sql", "git", "rest")),
            new JobOffer("Backend Developer", "mid", "IT", "backend",
                    List.of("java", "spring", "sql", "docker", "microservices", "ci/cd")),
            new JobOffer("Backend Developer", "senior", "IT", "backend",
                    List.of("java", "spring", "sql", "docker", "kubernetes", "aws", "architecture")),

            // ================= FRONTEND =================
            new JobOffer("Frontend Developer", "junior", "IT", "frontend",
                    List.of("html", "css", "javascript", "git")),
            new JobOffer("Frontend Developer", "mid", "IT", "frontend",
                    List.of("react", "javascript", "typescript", "api")),
            new JobOffer("Frontend Developer", "senior", "IT", "frontend",
                    List.of("react", "typescript", "performance", "testing", "architecture")),

            // ================= FULLSTACK =================
            new JobOffer("Fullstack Developer", "junior", "IT", "fullstack",
                    List.of("java", "spring", "html", "css")),
            new JobOffer("Fullstack Developer", "mid", "IT", "fullstack",
                    List.of("java", "spring", "react", "sql", "api")),
            new JobOffer("Fullstack Developer", "senior", "IT", "fullstack",
                    List.of("java", "spring", "react", "docker", "aws", "architecture")),

            // ================= DATA =================
            new JobOffer("Data Analyst", "junior", "Data", "analysis",
                    List.of("excel", "sql", "data analysis")),
            new JobOffer("Data Analyst", "mid", "Data", "analysis",
                    List.of("sql", "python", "power bi", "visualization")),
            new JobOffer("Data Analyst", "senior", "Data", "analysis",
                    List.of("python", "machine learning", "statistics", "big data")),

            // ================= DEVOPS =================
            new JobOffer("DevOps Engineer", "junior", "IT", "devops",
                    List.of("linux", "git", "docker")),
            new JobOffer("DevOps Engineer", "mid", "IT", "devops",
                    List.of("docker", "kubernetes", "ci/cd", "aws")),
            new JobOffer("DevOps Engineer", "senior", "IT", "devops",
                    List.of("kubernetes", "aws", "terraform", "monitoring")),

            // ================= HOSTELERÍA =================
            new JobOffer("Camarero", "junior", "Hostelería", "sala",
                    List.of("atencion al cliente", "toma de pedidos", "limpieza")),
            new JobOffer("Camarero", "mid", "Hostelería", "sala",
                    List.of("caja", "gestion de sala", "resolucion de incidencias")),
            new JobOffer("Camarero", "senior", "Hostelería", "sala",
                    List.of("organizacion de turnos", "formacion de equipo")),

            // ================= ELECTRICIDAD =================
            new JobOffer("Electricista", "junior", "Industria", "tecnico",
                    List.of("instalaciones electricas", "cableado","Conexiones Eléctricas",
                            "Instalación de Redes",
                            "Conexión Fotovoltaica")),
            new JobOffer("Electricista", "mid", "Industria", "tecnico",
                    List.of("cuadros electricos", "diagnostico de averias")),
            new JobOffer("Electricista", "senior", "Industria", "tecnico",
                    List.of("automatismos", "plc", "normativa electrica")),

            // ================= SANIDAD =================
            new JobOffer("Enfermero", "junior", "Sanidad", "asistencial",
                    List.of("cuidados basicos", "inyecciones", "historial clinico")),
            new JobOffer("Enfermero", "mid", "Sanidad", "asistencial",
                    List.of("urgencias", "hospitalizacion", "tratamientos")),
            new JobOffer("Enfermero", "senior", "Sanidad", "gestion",
                    List.of("coordinacion", "gestion de equipo", "protocolos")),

            // ================= MARKETING =================
            new JobOffer("Marketing Specialist", "junior", "Marketing", "digital",
                    List.of("redes sociales", "contenido", "seo")),
            new JobOffer("Marketing Specialist", "mid", "Marketing", "digital",
                    List.of("seo", "sem", "analytics", "email marketing")),
            new JobOffer("Marketing Specialist", "senior", "Marketing", "estrategia",
                    List.of("estrategia digital", "branding", "funnels", "growth"))
    );

    public List<JobOffer> findAll() {
        return offers;
    }

    public List<JobOffer> findBySector(String sector) {
        return offers.stream()
                .filter(offer -> offer.getSector().equalsIgnoreCase(sector))
                .toList();
    }

    public List<JobOffer> findBySectorAndRole(String sector, String role) {
        return offers.stream()
                .filter(offer -> offer.getSector().equalsIgnoreCase(sector)
                        && offer.getRole().equalsIgnoreCase(role))
                .toList();
    }
}
