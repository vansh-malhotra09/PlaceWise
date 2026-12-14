package com.placewise.service;

import com.placewise.dao.AdminSettingsDAO;
import com.placewise.dao.PlacementStatisticsDAO;
import com.placewise.database.DatabaseConnection;
import com.placewise.exception.AuthorizationException;
import com.placewise.model.ATSResult;
import com.placewise.model.AdminSetting;
import com.placewise.model.Application;
import com.placewise.model.PlacementDrive;
import com.placewise.model.PlacementStatistics;
import com.placewise.model.Student;
import com.placewise.security.SessionManager;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service aggregating administrative reports, global configurations, and dashboard KPIs.
 * Uses Java Streams API for real-time aggregation and reporting across students,
 * applications, drives, and ATS results. All operations require administrator authorization.
 */
public class AdminService {

    /**
     * Immutable DTO representing a flattened Stream-generated ATS report row.
     */
    public record ATSReportRow(
            int analysisId,
            String studentName,
            String companyName,
            String jobRole,
            int overallScore,
            int borderlineUsed,
            boolean eligible
    ) {
    }

    private final PlacementStatisticsDAO statsDAO = new PlacementStatisticsDAO();
    private final AdminSettingsDAO settingsDAO = new AdminSettingsDAO();
    private final StudentService studentService = new StudentService();
    private final ATSService atsService = new ATSService();
    private final MockDataStore mockStore = MockDataStore.getInstance();

    private void requireAdmin() {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Access denied: Administrator privileges required.");
        }
    }

    public PlacementStatistics getDashboardStatistics() {
        requireAdmin();
        if (DatabaseConnection.getInstance().isAvailable()) {
            return statsDAO.getStatistics();
        }

        // Compute all KPI metrics dynamically from MockDataStore using Java Streams
        PlacementStatistics stats = new PlacementStatistics();
        int totalStudents = mockStore.students.size();
        int totalCompanies = mockStore.companies.size();
        int activeDrives = (int) mockStore.drives.values().stream()
                .filter(PlacementDrive::isActive)
                .count();
        int totalApps = mockStore.applications.size();
        int placed = (int) mockStore.applications.values().stream()
                .filter(a -> a.getStatus() == Application.ApplicationStatus.SELECTED)
                .map(Application::getStudentId)
                .distinct()
                .count();

        DoubleSummaryStatistics packageStats = mockStore.drives.values().stream()
                .filter(PlacementDrive::isActive)
                .mapToDouble(PlacementDrive::getPackageLpa)
                .summaryStatistics();

        double avgPackage = packageStats.getCount() > 0 ? Math.round(packageStats.getAverage() * 100.0) / 100.0 : 0.0;
        double highestPackage = mockStore.drives.values().stream()
                .mapToDouble(PlacementDrive::getPackageLpa)
                .max()
                .orElse(0.0);

        double avgAts = mockStore.atsResults.values().stream()
                .mapToInt(ATSResult::getOverallScore)
                .average()
                .orElse(0.0);
        double roundedAvgAts = Math.round(avgAts * 10.0) / 10.0;

        stats.setTotalStudents(totalStudents);
        stats.setTotalCompanies(totalCompanies);
        stats.setActiveDrives(activeDrives);
        stats.setTotalApplications(totalApps);
        stats.setStudentsPlaced(placed);
        stats.setPlacementPercentage(totalStudents > 0 ? Math.round(((double) placed / totalStudents) * 1000.0) / 10.0 : 0.0);
        stats.setAveragePackage(avgPackage);
        stats.setHighestPackage(Math.round(highestPackage * 100.0) / 100.0);
        stats.setAverageAtsScore(roundedAvgAts);
        stats.setEligibleStudents((int) mockStore.students.values().stream()
                .filter(s -> s.getCgpa() >= 6.0 && s.getActiveBacklogs() == 0)
                .count());

        return stats;
    }

    /**
     * Aggregates placed students by engineering branch using JDBC or Java Streams.
     */
    public Map<String, Integer> getPlacementsByBranch() {
        requireAdmin();
        if (DatabaseConnection.getInstance().isAvailable()) {
            return statsDAO.getPlacementsByBranch();
        }
        return mockStore.applications.values().stream()
                .filter(a -> a.getStatus() == Application.ApplicationStatus.SELECTED)
                .map(Application::getStudentId)
                .distinct()
                .map(mockStore.students::get)
                .filter(s -> s != null)
                .collect(Collectors.groupingBy(
                        s -> s.getBranch() != null && !s.getBranch().isBlank() ? s.getBranch() : "Other",
                        LinkedHashMap::new,
                        Collectors.summingInt(s -> 1)
                ));
    }

    /**
     * Aggregates application counts grouped by application lifecycle status.
     */
    public Map<String, Integer> getApplicationsByStatus() {
        requireAdmin();
        if (DatabaseConnection.getInstance().isAvailable()) {
            return statsDAO.getApplicationsByStatus();
        }
        return mockStore.applications.values().stream()
                .filter(a -> a.getStatus() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getStatus().name(),
                        LinkedHashMap::new,
                        Collectors.summingInt(a -> 1)
                ));
    }

    /**
     * Aggregates active drive packages into salary brackets via Java Streams.
     */
    public Map<String, Integer> getSalaryDistribution() {
        requireAdmin();
        if (DatabaseConnection.getInstance().isAvailable()) {
            return statsDAO.getSalaryDistribution();
        }
        Map<String, Integer> brackets = new LinkedHashMap<>();
        brackets.put("3 - 6 LPA", 0);
        brackets.put("6 - 10 LPA", 0);
        brackets.put("10 - 20 LPA", 0);
        brackets.put("20+ LPA", 0);

        Map<String, Integer> counted = mockStore.drives.values().stream()
                .filter(PlacementDrive::isActive)
                .collect(Collectors.groupingBy(
                        d -> PlacementStatisticsDAO.classifySalaryBracket(d.getPackageLpa()),
                        Collectors.summingInt(d -> 1)
                ));
        brackets.putAll(counted);
        return brackets;
    }

    /**
     * Stream-based ATS audit report with keyword and pass/fail filtering.
     */
    public List<ATSReportRow> getATSReportRows(String searchKeyword, String resultFilter) {
        requireAdmin();
        String kw = searchKeyword != null ? searchKeyword.trim().toLowerCase() : "";
        boolean passOnly = "PASSED Only".equals(resultFilter);
        boolean failOnly = "FAILED Only".equals(resultFilter);

        return studentService.getAllStudents().stream()
                .flatMap(student -> atsService.getStudentHistory(student.getId()).stream()
                        .map(ar -> new ATSReportRow(
                                ar.getId(),
                                student.getFullName() != null ? student.getFullName() : "",
                                ar.getCompanyName() != null ? ar.getCompanyName() : "N/A",
                                ar.getJobRole() != null ? ar.getJobRole() : "N/A",
                                ar.getOverallScore(),
                                ar.getBorderlineUsed(),
                                ar.isEligible()
                        )))
                .filter(row -> !passOnly || row.eligible())
                .filter(row -> !failOnly || !row.eligible())
                .filter(row -> kw.isEmpty()
                        || row.studentName().toLowerCase().contains(kw)
                        || row.companyName().toLowerCase().contains(kw)
                        || row.jobRole().toLowerCase().contains(kw))
                .sorted(Comparator.comparingInt(ATSReportRow::analysisId).reversed())
                .collect(Collectors.toList());
    }

    public List<AdminSetting> getAllSettings() {
        requireAdmin();
        if (DatabaseConnection.getInstance().isAvailable()) {
            return settingsDAO.findAll();
        }
        return mockStore.adminSettings.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new AdminSetting(e.getKey(), e.getValue(), "", 1))
                .collect(Collectors.toList());
    }

    public void updateSetting(String key, String value, Integer updatedBy) {
        requireAdmin();
        if (DatabaseConnection.getInstance().isAvailable()) {
            settingsDAO.updateValue(key, value, updatedBy);
        } else {
            mockStore.adminSettings.put(key, value);
        }
    }
}