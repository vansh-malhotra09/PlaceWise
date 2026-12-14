package com.placewise.service;

import com.placewise.ats.EligibilityChecker;
import com.placewise.dao.ApplicationDAO;
import com.placewise.dao.NotificationDAO;
import com.placewise.database.DatabaseConnection;
import com.placewise.exception.AuthorizationException;
import com.placewise.exception.EligibilityException;
import com.placewise.exception.PlaceWiseException;
import com.placewise.exception.ValidationException;
import com.placewise.model.ATSResult;
import com.placewise.model.Application;
import com.placewise.model.Notification;
import com.placewise.model.PlacementDrive;
import com.placewise.model.Student;
import com.placewise.security.SessionManager;
import com.placewise.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing placement applications, duplicate checks, status progression, and notification alerts.
 */
public class ApplicationService {

    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final MockDataStore mockStore = MockDataStore.getInstance();

    public Application apply(Student student, PlacementDrive drive, int atsResultId) {
        if (student == null || drive == null) {
            throw new PlaceWiseException("Invalid application parameters.");
        }

        // Enforce student session identity: never trust an ID passed from UI
        int currentStudentId = SessionManager.getInstance().getCurrentStudentId();
        if (currentStudentId <= 0 || student.getId() != currentStudentId) {
            throw new AuthorizationException("Unauthorized application attempt: session mismatch.");
        }

        // Re-check eligibility on the server side when Apply is clicked
        EligibilityService eligibilityService = new EligibilityService();
        EligibilityChecker.EligibilityEvaluation eval = eligibilityService.evaluateDrive(student, drive);
        if (!eval.isEligible()) {
            throw new EligibilityException("Application rejected: You do not satisfy the academic and ATS eligibility requirements for "
                    + drive.getCompanyName() + ". " + eval.getSummaryReasons());
        }

        // Derive ATS Result ID from student's verified screening if not provided
        if (atsResultId <= 0) {
            ATSService atsService = new ATSService();
            Optional<ATSResult> atsOpt = atsService.getLatestResult(student.getId(), drive.getId());
            atsResultId = atsOpt.map(ATSResult::getId).orElse(0);
        }

        // Prevent duplicate applications
        boolean alreadyApplied = false;
        if (DatabaseConnection.getInstance().isAvailable()) {
            alreadyApplied = applicationDAO.existsByStudentAndDrive(student.getId(), drive.getId());
        } else {
            alreadyApplied = mockStore.applications.values().stream()
                    .anyMatch(a -> a.getStudentId() == student.getId() && a.getDriveId() == drive.getId());
        }

        if (alreadyApplied) {
            throw new PlaceWiseException("You have already submitted an application for " + drive.getCompanyName() + " (" + drive.getJobRole() + ").");
        }

        Application app = new Application();
        app.setStudentId(student.getId());
        app.setDriveId(drive.getId());
        app.setAtsResultId(atsResultId);
        app.setStatus(Application.ApplicationStatus.APPLIED);
        app.setAppliedAt(LocalDateTime.now());
        app.setRemarks("Application submitted successfully.");
        app.setStudentName(student.getFullName());
        app.setCompanyName(drive.getCompanyName());
        app.setJobRole(drive.getJobRole());
        app.setPackageLpa(drive.getPackageLpa());

        if (DatabaseConnection.getInstance().isAvailable()) {
            int appId = applicationDAO.create(app);
            app.setId(appId);
        } else {
            int appId = mockStore.nextAppId();
            app.setId(appId);
            mockStore.applications.put(appId, app);
        }
        dispatchStudentNotification(student.getUserId(),
                "Application Submitted: " + drive.getCompanyName(),
                "Your application for " + drive.getJobRole() + " has been successfully submitted.",
                Notification.NotificationType.APPLICATION_UPDATE);

        return app;
    }

    public List<Application> getStudentApplications(int studentId) {
        if (!SessionManager.getInstance().isAdmin() && SessionManager.getInstance().getCurrentStudentId() != studentId) {
            throw new AuthorizationException("Students can only view their own applications.");
        }
        if (DatabaseConnection.getInstance().isAvailable()) {
            return applicationDAO.findByStudent(studentId);
        }
        return mockStore.applications.values().stream()
                .filter(a -> a.getStudentId() == studentId)
                .sorted((x, y) -> y.getAppliedAt().compareTo(x.getAppliedAt()))
                .collect(Collectors.toList());
    }

    public List<Application> getAllApplications() {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can view all candidate applications.");
        }
        if (DatabaseConnection.getInstance().isAvailable()) {
            return applicationDAO.findAll();
        }
        return new ArrayList<>(mockStore.applications.values());
    }

    public boolean updateStatus(int applicationId, Application.ApplicationStatus newStatus, String remarks, int studentUserId) {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can update application statuses.");
        }
        if (applicationId <= 0 || newStatus == null) {
            throw new ValidationException("Valid application ID and target status are required.", "applicationId");
        }
        int targetUserId = studentUserId > 0 ? studentUserId : resolveStudentUserId(applicationId);
        String cleanRemarks = ValidationUtil.isNonEmpty(remarks) ? remarks.trim() : "Status updated by administrator.";

        boolean ok;
        if (DatabaseConnection.getInstance().isAvailable()) {
            ok = applicationDAO.updateStatus(applicationId, newStatus, cleanRemarks);
        } else {
            Application a = mockStore.applications.get(applicationId);
            if (a == null) {
                throw new ValidationException("Application #" + applicationId + " not found.", "applicationId");
            }
            a.setStatus(newStatus);
            a.setRemarks(cleanRemarks);
            a.setUpdatedAt(LocalDateTime.now());
            ok = true;
        }
        if (ok && targetUserId > 0) {
            dispatchStudentNotification(targetUserId,
                    "Application Status Update: " + newStatus.name(),
                    "Your application status has been updated to " + newStatus.name() + ". Remarks: " + cleanRemarks,
                    Notification.NotificationType.APPLICATION_UPDATE);
        }
        return ok;
    }

    public boolean scheduleInterview(int applicationId, LocalDateTime interviewDate, String remarks, int studentUserId) {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can schedule candidate interviews.");
        }
        if (applicationId <= 0 || interviewDate == null) {
            throw new ValidationException("Valid application ID and interview date are required.", "interviewDate");
        }
        int targetUserId = studentUserId > 0 ? studentUserId : resolveStudentUserId(applicationId);
        String cleanRemarks = ValidationUtil.isNonEmpty(remarks) ? remarks.trim() : "Interview scheduled.";

        boolean ok;
        if (DatabaseConnection.getInstance().isAvailable()) {
            ok = applicationDAO.scheduleInterview(applicationId, interviewDate, cleanRemarks);
        } else {
            Application a = mockStore.applications.get(applicationId);
            if (a == null) {
                throw new ValidationException("Application #" + applicationId + " not found.", "applicationId");
            }
            a.setStatus(Application.ApplicationStatus.INTERVIEW_SCHEDULED);
            a.setInterviewDate(interviewDate);
            a.setRemarks(cleanRemarks);
            a.setUpdatedAt(LocalDateTime.now());
            ok = true;
        }
        if (ok && targetUserId > 0) {
            dispatchStudentNotification(targetUserId,
                    "Interview Scheduled!",
                    "Your interview has been scheduled for " + interviewDate.toLocalDate() + " at " +
                            interviewDate.toLocalTime() + ". Details: " + cleanRemarks,
                    Notification.NotificationType.INFO);
        }
        return ok;
    }

    private int resolveStudentUserId(int applicationId) {
        Optional<Application> appOpt = DatabaseConnection.getInstance().isAvailable()
                ? applicationDAO.findById(applicationId)
                : Optional.ofNullable(mockStore.applications.get(applicationId));
        if (appOpt.isEmpty()) {
            return 0;
        }
        int studentId = appOpt.get().getStudentId();
        StudentService studentService = new StudentService();
        return studentService.getStudentById(studentId).map(Student::getUserId).orElse(0);
    }

    private void dispatchStudentNotification(int studentUserId, String title, String message, Notification.NotificationType type) {
        if (studentUserId <= 0) return;
        Notification notif = new Notification(studentUserId, title, message, type);
        if (DatabaseConnection.getInstance().isAvailable()) {
            notificationDAO.create(notif);
        } else {
            int nId = mockStore.nextNotifId();
            notif.setId(nId);
            mockStore.notifications.put(nId, notif);
        }
    }
}
