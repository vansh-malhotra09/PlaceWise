package com.placewise.service;

import com.placewise.ats.EligibilityChecker;
import com.placewise.model.ATSResult;
import com.placewise.model.PlacementDrive;
import com.placewise.model.Student;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service enforcing company academic criteria, ATS thresholds, and secure access restrictions.
 */
public class EligibilityService {

    private final EligibilityChecker checker = new EligibilityChecker();
    private final PlacementDriveService driveService = new PlacementDriveService();
    private final ATSService atsService = new ATSService();

    /**
     * Checks if a student is eligible for a given placement drive based on their latest ATS result.
     */
    public EligibilityChecker.EligibilityEvaluation evaluateDrive(Student student, PlacementDrive drive) {
        if (student == null || drive == null) {
            return new EligibilityChecker.EligibilityEvaluation(false, false, List.of("Invalid candidate or drive reference."));
        }

        // Fetch latest ATS result for this student & drive
        Optional<ATSResult> atsOpt = atsService.getLatestResult(student.getId(), drive.getId());
        if (atsOpt.isEmpty()) {
            return new EligibilityChecker.EligibilityEvaluation(false, false,
                    List.of("Resume screening required: You have not yet analyzed your resume for this drive."));
        }

        ATSResult result = atsOpt.get();
        int borderline = drive.getAtsMinScore() > 0 ? drive.getAtsMinScore() : atsService.getConfiguredBorderline();

        return checker.evaluate(student, drive, result.getOverallScore(), borderline);
    }

    /**
     * Returns the list of placement drives for which the student has passed BOTH ATS and academic eligibility.
     */
    public List<PlacementDrive> getEligibleDrives(Student student) {
        if (student == null) return Collections.emptyList();

        return driveService.getActiveDrives().stream()
                .filter(drive -> {
                    EligibilityChecker.EligibilityEvaluation eval = evaluateDrive(student, drive);
                    return eval.isEligible();
                })
                .collect(Collectors.toList());
    }

    /**
     * Checks whether student has passed ATS screening for AT LEAST one active placement drive.
     * This controls unlocking of the Eligible Companies page.
     */
    public boolean canAccessEligibleCompaniesPage(Student student) {
        if (student == null) return false;
        List<ATSResult> history = atsService.getStudentHistory(student.getId());
        int defaultBorderline = atsService.getConfiguredBorderline();

        return history.stream().anyMatch(ar -> {
            int needed = ar.getBorderlineUsed() > 0 ? ar.getBorderlineUsed() : defaultBorderline;
            return ar.getOverallScore() >= needed;
        });
    }
}
