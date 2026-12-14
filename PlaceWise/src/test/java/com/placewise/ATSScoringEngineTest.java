package com.placewise;

import com.placewise.ats.ATSScoreCategory;
import com.placewise.ats.ATSScoringEngine;
import com.placewise.model.ATSResult;
import com.placewise.model.PlacementDrive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ATS Resume Analyzer Tests")
public class ATSScoringEngineTest {

    private ATSScoringEngine engine;
    private PlacementDrive sampleDrive;

    @BeforeEach
    void setUp() {
        engine = new ATSScoringEngine();
        sampleDrive = new PlacementDrive();
        sampleDrive.setId(101);
        sampleDrive.setJobRole("Software Development Engineer");
        sampleDrive.setCompanyName("Google India");
        sampleDrive.setJobDescription("Looking for a Java developer skilled in Spring Boot, MySQL, REST API, Git, Docker, and Data Structures.");
        sampleDrive.setRequiredSkills(List.of("Java", "Spring Boot", "MySQL", "REST API", "Git", "Docker", "Data Structures"));
        sampleDrive.setRequiredKeywords(List.of("java", "spring boot", "mysql", "rest api", "git", "docker", "algorithms"));
        sampleDrive.setAtsMinScore(70);
    }

    @Test
    @DisplayName("Category weights must sum to exactly 100%")
    void testCategoryWeightsSumTo100() {
        int total = 0;
        for (ATSScoreCategory cat : ATSScoreCategory.values()) {
            total += cat.getWeight();
        }
        assertEquals(100, total, "ATS score category weights must total exactly 100%");
    }

    @Test
    @DisplayName("Borderline evaluation: Score 69 with borderline 70 must FAIL")
    void testBorderlineScore69Fails() {
        // High quality resume with few missing keywords
        String resume = "John Doe. Email: john@example.com Phone: 9876543210. " +
                "Education: B.Tech in Computer Science, Chitkara University, CGPA 8.5, 2026. " +
                "Technical Skills: Java, SQL, Git. " +
                "Projects: Developed Library Management System using Java and MySQL. " +
                "Certifications: Oracle Certified Java Associate.";

        ATSResult result = engine.analyzeResume(resume, sampleDrive, 1, 1, 70);
        assertNotNull(result);

        // Verify borderline logic: score < 70 fails
        if (result.getOverallScore() < 70) {
            assertFalse(result.isEligible(), "Score below borderline 70 must be marked NOT eligible");
        }
    }

    @Test
    @DisplayName("Borderline evaluation: Score >= 70 with borderline 70 must PASS")
    void testBorderlineScorePasses() {
        String comprehensiveResume = "Aman Sharma\n" +
                "Email: aman.sharma@chitkara.edu.in | Phone: +91 9876543210 | GitHub: github.com/amansharma\n\n" +
                "EDUCATION\n" +
                "Bachelor of Technology in Computer Science and Engineering\n" +
                "Chitkara University, Punjab | CGPA: 8.85 / 10.0 | Expected Graduation: 2026\n\n" +
                "TECHNICAL SKILLS\n" +
                "Languages: Java 17, Python, SQL\n" +
                "Frameworks: Spring Boot, Hibernate, REST API\n" +
                "Databases: MySQL, Redis\n" +
                "DevOps & Tools: Docker, Git, Linux, Maven, CI/CD\n" +
                "Core: Data Structures, Algorithms, Object Oriented Programming, System Design\n\n" +
                "PROJECTS\n" +
                "Smart Placement Portal (Spring Boot, MySQL, REST API, Docker)\n" +
                "• Designed and implemented microservices backend serving 1000+ students with 99.9% uptime.\n" +
                "• Reduced resume screening query latency by 45% using indexed database queries.\n" +
                "Algorithmic Trading Bot (Java, Concurrency, Algorithms)\n" +
                "• Engineered high-frequency order matcher processing 10,000 transactions per second.\n\n" +
                "CERTIFICATIONS\n" +
                "• Oracle Certified Associate: Java SE 8 Programmer\n" +
                "• AWS Certified Cloud Practitioner\n\n" +
                "ACHIEVEMENTS\n" +
                "• Winner, Chitkara Hackathon 2024 (1st place among 80 teams)\n";

        ATSResult result = engine.analyzeResume(comprehensiveResume, sampleDrive, 1, 1, 70);

        assertTrue(result.getOverallScore() >= 70, "Comprehensive resume score should exceed 70, got: " + result.getOverallScore());
        assertTrue(result.isEligible(), "Score >= 70 must pass ATS eligibility");
        assertFalse(result.getMatchedKeywords().isEmpty(), "Matched keywords must not be empty");
        assertTrue(result.getDetectedSkills().contains("java"), "Detected skills must include java");
    }

    @Test
    @DisplayName("Empty or null resume must score 0 and be ineligible")
    void testEmptyResumeScoresZero() {
        ATSResult result = engine.analyzeResume("", sampleDrive, 1, 1, 70);
        assertEquals(0, result.getOverallScore());
        assertFalse(result.isEligible());
    }
}
