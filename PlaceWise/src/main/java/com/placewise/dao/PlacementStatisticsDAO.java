package com.placewise.dao;

import com.placewise.model.PlacementStatistics;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC Data Access Object for computing placement statistics and dashboard analytics.
 */
public class PlacementStatisticsDAO extends BaseDAO {

    private static final Logger LOGGER = Logger.getLogger(PlacementStatisticsDAO.class.getName());

    public PlacementStatistics getStatistics() {
        PlacementStatistics stats = new PlacementStatistics();
        Connection conn = null;
        try {
            conn = getConnection();

            // Total Students
            stats.setTotalStudents(queryCount(conn, "SELECT COUNT(*) FROM students"));

            // Total Companies
            stats.setTotalCompanies(queryCount(conn, "SELECT COUNT(*) FROM companies"));

            // Active Drives
            stats.setActiveDrives(queryCount(conn, "SELECT COUNT(*) FROM placement_drives WHERE is_active = TRUE"));

            // Total Applications
            stats.setTotalApplications(queryCount(conn, "SELECT COUNT(*) FROM applications"));

            // Students Placed (Selected)
            int placed = queryCount(conn, "SELECT COUNT(DISTINCT student_id) FROM applications WHERE status = 'SELECTED'");
            stats.setStudentsPlaced(placed);

            // Placement Percentage
            if (stats.getTotalStudents() > 0) {
                double pct = ((double) placed / stats.getTotalStudents()) * 100.0;
                stats.setPlacementPercentage(Math.round(pct * 10.0) / 10.0);
            }

            // Average Package
            stats.setAveragePackage(queryDouble(conn, "SELECT COALESCE(AVG(package_lpa), 0.0) FROM placement_drives WHERE is_active = TRUE"));

            // Highest Package
            stats.setHighestPackage(queryDouble(conn, "SELECT COALESCE(MAX(package_lpa), 0.0) FROM placement_drives"));

            // Average ATS Score
            stats.setAverageAtsScore(queryDouble(conn, "SELECT COALESCE(AVG(overall_score), 0.0) FROM ats_results"));

            // Eligible Students (e.g. CGPA >= 6.0 and backlogs = 0)
            stats.setEligibleStudents(queryCount(conn, "SELECT COUNT(*) FROM students WHERE cgpa >= 6.0 AND active_backlogs = 0"));

        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to compute placement statistics via JDBC", e);
        } finally {
            releaseConnection(conn);
        }
        return stats;
    }

    public Map<String, Integer> getPlacementsByBranch() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT s.branch, COUNT(DISTINCT a.student_id) AS cnt " +
                "FROM applications a " +
                "JOIN students s ON a.student_id = s.id " +
                "WHERE a.status = 'SELECTED' " +
                "GROUP BY s.branch";
        Connection conn = null;
        try {
            conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String b = rs.getString("branch");
                    map.put(b != null ? b : "Other", rs.getInt("cnt"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to query placements by branch via JDBC", e);
        } finally {
            releaseConnection(conn);
        }
        return map;
    }

    public Map<String, Integer> getApplicationsByStatus() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT status, COUNT(*) AS cnt FROM applications GROUP BY status";
        Connection conn = null;
        try {
            conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("status"), rs.getInt("cnt"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to query applications by status via JDBC", e);
        } finally {
            releaseConnection(conn);
        }
        return map;
    }

    public Map<String, Integer> getSalaryDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("3 - 6 LPA", 0);
        map.put("6 - 10 LPA", 0);
        map.put("10 - 20 LPA", 0);
        map.put("20+ LPA", 0);
        String sql = "SELECT package_lpa FROM placement_drives WHERE is_active = TRUE";
        Connection conn = null;
        try {
            conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double lpa = rs.getDouble("package_lpa");
                    String bucket = classifySalaryBracket(lpa);
                    map.put(bucket, map.getOrDefault(bucket, 0) + 1);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to query salary distribution via JDBC", e);
        } finally {
            releaseConnection(conn);
        }
        return map;
    }

    public static String classifySalaryBracket(double packageLpa) {
        if (packageLpa < 6.0) return "3 - 6 LPA";
        if (packageLpa < 10.0) return "6 - 10 LPA";
        if (packageLpa <= 20.0) return "10 - 20 LPA";
        return "20+ LPA";
    }

    private int queryCount(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private double queryDouble(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            double v = rs.next() ? rs.getDouble(1) : 0.0;
            return Math.round(v * 100.0) / 100.0;
        }
    }
}
