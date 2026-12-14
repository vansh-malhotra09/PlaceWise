package com.placewise;

import com.placewise.ats.EligibilityChecker;
import com.placewise.model.PlacementDrive;
import com.placewise.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Academic & Borderline Eligibility Engine Tests")
public class EligibilityCheckerTest {

    private EligibilityChecker checker;
    private PlacementDrive drive;
    private Student eligibleStudent;

    @BeforeEach
    void setUp() {
        checker = new EligibilityChecker();

        drive = new PlacementDrive();
        drive.setId(1);
        drive.setJobRole("Software Development Engineer");
        drive.setMinCgpa(7.5);
        drive.setMaxBacklogs(0);
        drive.setEligibleBranches("CSE, IT");
        drive.setGraduationYear(2025);
        drive.setActive(true);
        drive.setApplicationDeadline(LocalDateTime.now().plusDays(10));
        drive.setAtsMinScore(70);

        eligibleStudent = new Student();
        eligibleStudent.setId(1);
        eligibleStudent.setFullName("Aman Sharma");
        eligibleStudent.setCgpa(8.5);
        eligibleStudent.setActiveBacklogs(0);
        eligibleStudent.setBranch("CSE");
        eligibleStudent.setGraduationYear(2025);
    }

    @Test
    @DisplayName("Boundary check: ATS score 69 with borderline 70 must FAIL")
    void testScore69FailsBorderline70() {
        EligibilityChecker.EligibilityEvaluation eval = checker.evaluate(eligibleStudent, drive, 69, 70);
        assertFalse(eval.isEligible(), "Score 69 must fail with borderline 70");
        assertFalse(eval.isAtsPassed(), "ATS passed must be false");
        assertTrue(eval.isAcademicPassed(), "Academic passed should be true");
    }

    @Test
    @DisplayName("Boundary check: ATS score exactly 70 with borderline 70 must PASS")
    void testScore70PassesBorderline70() {
        EligibilityChecker.EligibilityEvaluation eval = checker.evaluate(eligibleStudent, drive, 70, 70);
        assertTrue(eval.isEligible(), "Score exactly 70 must pass with borderline 70");
        assertTrue(eval.isAtsPassed(), "ATS passed must be true");
        assertTrue(eval.isAcademicPassed(), "Academic passed must be true");
    }

    @Test
    @DisplayName("Boundary check: ATS score 85 with borderline 70 must PASS")
    void testScore85PassesBorderline70() {
        EligibilityChecker.EligibilityEvaluation eval = checker.evaluate(eligibleStudent, drive, 85, 70);
        assertTrue(eval.isEligible(), "Score 85 must pass with borderline 70");
        assertTrue(eval.isAtsPassed());
        assertTrue(eval.isAcademicPassed());
    }

    @Test
    @DisplayName("Academic Rejection: CGPA below requirement fails even with high ATS score")
    void testLowCgpaFails() {
        eligibleStudent.setCgpa(7.2); // Below 7.5
        EligibilityChecker.EligibilityEvaluation eval = checker.evaluate(eligibleStudent, drive, 90, 70);
        assertFalse(eval.isEligible());
        assertTrue(eval.isAtsPassed());
        assertFalse(eval.isAcademicPassed());
        assertTrue(eval.getSummaryReasons().contains("CGPA"));
    }

    @Test
    @DisplayName("Academic Rejection: Active backlogs fail")
    void testActiveBacklogsFail() {
        eligibleStudent.setActiveBacklogs(1); // Exceeds 0
        EligibilityChecker.EligibilityEvaluation eval = checker.evaluate(eligibleStudent, drive, 90, 70);
        assertFalse(eval.isEligible());
        assertFalse(eval.isAcademicPassed());
        assertTrue(eval.getSummaryReasons().contains("backlogs"));
    }

    @Test
    @DisplayName("Academic Rejection: Ineligible branch fails")
    void testIneligibleBranchFails() {
        eligibleStudent.setBranch("ME"); // Not in CSE, IT
        EligibilityChecker.EligibilityEvaluation eval = checker.evaluate(eligibleStudent, drive, 90, 70);
        assertFalse(eval.isEligible());
        assertFalse(eval.isAcademicPassed());
        assertTrue(eval.getSummaryReasons().contains("Branch"));
    }
}
