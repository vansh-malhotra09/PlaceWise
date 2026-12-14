package com.placewise;

import com.placewise.config.AppConfig;
import com.placewise.exception.ValidationException;
import com.placewise.model.Application;
import com.placewise.model.Company;
import com.placewise.model.Notification;
import com.placewise.model.PlacementDrive;
import com.placewise.model.PlacementStatistics;
import com.placewise.model.Role;
import com.placewise.model.Student;
import com.placewise.model.User;
import com.placewise.security.SessionManager;
import com.placewise.service.AdminService;
import com.placewise.service.ApplicationService;
import com.placewise.service.CompanyService;
import com.placewise.service.MockDataStore;
import com.placewise.service.NotificationService;
import com.placewise.service.PlacementDriveService;
import com.placewise.service.StudentService;
import com.placewise.util.ValidationUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Stream-Based Reporting, Input Validation & Bug Regression Tests")
public class ServiceValidationAndReportingTest {

    private AdminService adminService;
    private CompanyService companyService;
    private PlacementDriveService driveService;
    private StudentService studentService;
    private ApplicationService applicationService;
    private NotificationService notificationService;
    private SessionManager session;

    @BeforeEach
    void setUp() {
        adminService = new AdminService();
        companyService = new CompanyService();
        driveService = new PlacementDriveService();
        studentService = new StudentService();
        applicationService = new ApplicationService();
        notificationService = new NotificationService();
        session = SessionManager.getInstance();
        session.logout();
    }

    @AfterEach
    void tearDown() {
        session.logout();
    }

    private void loginAsAdmin() {
        User admin = new User("admin@placewise.com", "hash", Role.ADMIN);
        admin.setId(1);
        session.login(admin);
    }

    @Test
    @DisplayName("Stream reporting computes KPI statistics and groupings dynamically")
    void testAdminStreamReporting() {
        loginAsAdmin();

        PlacementStatistics stats = adminService.getDashboardStatistics();
        assertTrue(stats.getTotalStudents() > 0);
        assertTrue(stats.getActiveDrives() > 0);
        assertTrue(stats.getAveragePackage() > 0.0);
        assertTrue(stats.getHighestPackage() >= stats.getAveragePackage());
        assertTrue(stats.getAverageAtsScore() > 0.0);

        Map<String, Integer> byBranch = adminService.getPlacementsByBranch();
        assertFalse(byBranch.isEmpty(), "Branch placements map should reflect placed students");

        Map<String, Integer> byStatus = adminService.getApplicationsByStatus();
        assertFalse(byStatus.isEmpty(), "Application status map should reflect applications");

        Map<String, Integer> salaryBrackets = adminService.getSalaryDistribution();
        assertEquals(4, salaryBrackets.size(), "Salary brackets should include all 4 tiers");
        assertTrue(salaryBrackets.values().stream().mapToInt(Integer::intValue).sum() > 0);

        List<AdminService.ATSReportRow> passedAman = adminService.getATSReportRows("aman", "PASSED Only");
        assertFalse(passedAman.isEmpty(), "Stream ATS report should return Aman's passed analyses");
        assertTrue(passedAman.stream().allMatch(AdminService.ATSReportRow::eligible));
    }

    @Test
    @DisplayName("Company and PlacementDrive service validations reject invalid input")
    void testCompanyAndDriveValidation() {
        loginAsAdmin();

        Company badCompany = new Company("", "Tech", "https://example.com", "Bengaluru");
        assertThrows(ValidationException.class, () -> companyService.saveCompany(badCompany));

        Company badUrlCompany = new Company("Acme Corp", "Tech", "not a url", "Bengaluru");
        assertThrows(ValidationException.class, () -> companyService.saveCompany(badUrlCompany));

        PlacementDrive badDrive = new PlacementDrive();
        badDrive.setJobRole("Software Engineer");
        badDrive.setPackageLpa(-5.0);
        badDrive.setMinCgpa(7.0);
        badDrive.setMaxBacklogs(0);
        badDrive.setEligibleBranches("CSE");
        badDrive.setAtsMinScore(70);
        assertThrows(ValidationException.class, () -> driveService.saveDrive(badDrive));

        PlacementDrive invalidCgpaDrive = new PlacementDrive();
        invalidCgpaDrive.setJobRole("Software Engineer");
        invalidCgpaDrive.setPackageLpa(12.0);
        invalidCgpaDrive.setMinCgpa(11.5); // Invalid > 10.0
        invalidCgpaDrive.setMaxBacklogs(0);
        invalidCgpaDrive.setEligibleBranches("CSE");
        invalidCgpaDrive.setAtsMinScore(70);
        assertThrows(ValidationException.class, () -> driveService.saveDrive(invalidCgpaDrive));
    }

    @Test
    @DisplayName("Student profile and admin edit validations enforce valid fields")
    void testStudentValidation() {
        User studentUser = new User("aman.sharma@chitkara.edu.in", "hash", Role.STUDENT);
        studentUser.setId(11);
        session.login(studentUser);
        Student existing = MockDataStore.getInstance().students.get(1);
        session.setCurrentStudent(existing);

        Student badPhoneDraft = new Student(existing);
        badPhoneDraft.setPhone("123"); // Too short
        assertThrows(ValidationException.class, () -> studentService.updateProfile(badPhoneDraft));

        session.logout();
        loginAsAdmin();

        Student badAdminEdit = new Student(existing);
        badAdminEdit.setCgpa(10.5); // Out of 0-10 range
        assertThrows(ValidationException.class, () -> studentService.adminUpdateStudent(badAdminEdit));
    }

    @Test
    @DisplayName("Password policy accepts min 8 chars with letter and digit")
    void testPasswordPolicyMatchesDocumentation() {
        assertTrue(ValidationUtil.isStrongPassword("student123"));
        assertTrue(ValidationUtil.isStrongPassword("StrongPass1"));
        assertFalse(ValidationUtil.isStrongPassword("short1a"));
        assertFalse(ValidationUtil.isStrongPassword("onlyletters"));
        assertFalse(ValidationUtil.isStrongPassword("12345678"));
    }

    @Test
    @DisplayName("Updating application status notifies the actual applicant userId")
    void testUpdateStatusNotifiesActualApplicant() {
        loginAsAdmin();

        // Find any application belonging to a student whose userId != 11 (e.g., Priya Verma userId=12 or Rahul userId=13)
        MockDataStore store = MockDataStore.getInstance();
        Application otherApp = store.applications.values().stream()
                .filter(a -> a.getStudentId() != 1)
                .findFirst()
                .orElse(null);
        assertNotNull(otherApp, "Seed data should contain applications from non-Aman students");

        Student applicant = store.students.get(otherApp.getStudentId());
        assertNotNull(applicant);
        int targetUserId = applicant.getUserId();
        assertNotEquals(11, targetUserId);

        Application.ApplicationStatus origStatus = otherApp.getStatus();
        String origRemarks = otherApp.getRemarks();
        int beforeCount = notificationService.getUserNotifications(targetUserId).size();

        try {
            boolean updated = applicationService.updateStatus(otherApp.getId(), Application.ApplicationStatus.SHORTLISTED, "Automated test review", 0);
            assertTrue(updated);

            int afterCount = notificationService.getUserNotifications(targetUserId).size();
            assertEquals(beforeCount + 1, afterCount, "Notification must be sent to the actual applicant's userId");
        } finally {
            // Restore original mock data state
            otherApp.setStatus(origStatus);
            otherApp.setRemarks(origRemarks);
        }
    }
}
