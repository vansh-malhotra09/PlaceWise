package com.placewise.ats;

import com.placewise.model.PlacementDrive;
import com.placewise.model.Student;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Enforces company-specific and academic eligibility rules for candidates.
 * Checks CGPA, active backlogs, engineering branch, graduation year, deadline, and ATS threshold.
 */
public class EligibilityChecker {

    public static class EligibilityEvaluation {
        private final boolean eligible;
        private final boolean atsPassed;
        private final boolean academicPassed;
        private final List<String> rejectionReasons;

        public EligibilityEvaluation(boolean atsPassed, boolean academicPassed, List<String> rejectionReasons) {
            this.atsPassed = atsPassed;
            this.academicPassed = academicPassed;
            this.eligible = atsPassed && academicPassed;
            this.rejectionReasons = rejectionReasons != null ? rejectionReasons : Collections.emptyList();
        }

        public boolean isEligible() {
            return eligible;
        }

        public boolean isAtsPassed() {
            return atsPassed;
        }

        public boolean isAcademicPassed() {
            return academicPassed;
        }

        public List<String> getRejectionReasons() {
            return rejectionReasons;
        }

        public String getSummaryReasons() {
            if (eligible) return "Eligible: All academic and ATS requirements met.";
            return String.join("; ", rejectionReasons);
        }
    }

    /**
     * Checks academic eligibility (CGPA, backlogs, branch, graduation year, deadline).
     */
    public List<String> checkAcademicEligibility(Student student, PlacementDrive drive) {
        List<String> reasons = new ArrayList<>();

        if (student == null) {
            reasons.add("Student profile data is missing or incomplete.");
            return reasons;
        }
        if (drive == null) {
            reasons.add("Placement drive details could not be found.");
            return reasons;
        }

        // 1. CGPA Check
        if (drive.getMinCgpa() > 0.0 && student.getCgpa() < drive.getMinCgpa()) {
            reasons.add(String.format("CGPA %.2f is below the minimum required %.2f", student.getCgpa(), drive.getMinCgpa()));
        }

        // 2. Backlogs Check
        if (student.getActiveBacklogs() > drive.getMaxBacklogs()) {
            reasons.add(String.format("Active backlogs (%d) exceed maximum allowed (%d)",
                    student.getActiveBacklogs(), drive.getMaxBacklogs()));
        }

        // 3. Branch Check
        if (drive.getEligibleBranches() != null && !drive.getEligibleBranches().trim().isEmpty()) {
            String[] branches = drive.getEligibleBranches().split(",");
            boolean branchAllowed = false;
            String studentBranch = student.getBranch() != null ? student.getBranch().trim().toUpperCase() : "";

            for (String b : branches) {
                String cleanB = b.trim().toUpperCase();
                if (cleanB.equals("ALL") || cleanB.equals(studentBranch)) {
                    branchAllowed = true;
                    break;
                }
            }

            if (!branchAllowed) {
                reasons.add(String.format("Branch '%s' is not in eligible branches (%s)",
                        student.getBranch(), drive.getEligibleBranches()));
            }
        }

        // 4. Graduation Year Check
        if (drive.getGraduationYear() > 0 && student.getGraduationYear() > 0) {
            if (student.getGraduationYear() != drive.getGraduationYear()) {
                reasons.add(String.format("Graduation year %d does not match required batch %d",
                        student.getGraduationYear(), drive.getGraduationYear()));
            }
        }

        // 5. Application Deadline Check
        if (drive.getApplicationDeadline() != null && drive.getApplicationDeadline().isBefore(LocalDateTime.now())) {
            reasons.add("Application deadline has passed (" + drive.getApplicationDeadline().toLocalDate() + ")");
        }

        // 6. Active status check
        if (!drive.isActive()) {
            reasons.add("This placement drive is currently inactive or closed.");
        }

        return reasons;
    }

    /**
     * Complete eligibility evaluation: ATS score check + Academic requirements.
     * Note: A score exactly equal to borderline PASSES ATS screening.
     */
    public EligibilityEvaluation evaluate(Student student, PlacementDrive drive, int atsScore, int borderline) {
        List<String> allReasons = new ArrayList<>();

        boolean atsPassed = (atsScore >= borderline);
        if (!atsPassed) {
            allReasons.add(String.format("ATS score (%d/100) is below borderline threshold (%d/100)",
                    atsScore, borderline));
        }

        List<String> academicReasons = checkAcademicEligibility(student, drive);
        allReasons.addAll(academicReasons);

        boolean academicPassed = academicReasons.isEmpty();

        return new EligibilityEvaluation(atsPassed, academicPassed, allReasons);
    }
}
