package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.ATSResult;
import com.placewise.model.ATSScoreBreakdown;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for ats_results, ats_keywords, and ats_score_breakdown tables.
 */
public class ATSResultDAO extends BaseDAO {

    public Optional<ATSResult> findById(int id) {
        String sql = "SELECT ar.*, s.full_name AS student_name, c.name AS company_name, pd.job_role " +
                "FROM ats_results ar " +
                "JOIN students s ON ar.student_id = s.id " +
                "JOIN placement_drives pd ON ar.drive_id = pd.id " +
                "JOIN companies c ON pd.company_id = c.id " +
                "WHERE ar.id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToATSResult(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding ATS result by id: " + id, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<ATSResult> findByStudent(int studentId) {
        String sql = "SELECT ar.*, s.full_name AS student_name, c.name AS company_name, pd.job_role " +
                "FROM ats_results ar " +
                "JOIN students s ON ar.student_id = s.id " +
                "JOIN placement_drives pd ON ar.drive_id = pd.id " +
                "JOIN companies c ON pd.company_id = c.id " +
                "WHERE ar.student_id = ? ORDER BY ar.analyzed_at DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ATSResult> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToATSResult(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding ATS results for student: " + studentId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public Optional<ATSResult> findLatestByStudentAndDrive(int studentId, int driveId) {
        String sql = "SELECT ar.*, s.full_name AS student_name, c.name AS company_name, pd.job_role " +
                "FROM ats_results ar " +
                "JOIN students s ON ar.student_id = s.id " +
                "JOIN placement_drives pd ON ar.drive_id = pd.id " +
                "JOIN companies c ON pd.company_id = c.id " +
                "WHERE ar.student_id = ? AND ar.drive_id = ? ORDER BY ar.id DESC LIMIT 1";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, driveId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToATSResult(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding latest ATS result for student: " + studentId + ", drive: " + driveId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int create(ATSResult result) {
        String sql = "INSERT INTO ats_results (student_id, resume_id, drive_id, overall_score, " +
                "skills_score, keywords_score, projects_score, education_score, certifications_score, " +
                "completeness_score, matched_keywords, missing_keywords, detected_skills, is_eligible, " +
                "borderline_used, eligibility_reasons, analyzed_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, result.getStudentId());
            ps.setInt(2, result.getResumeId());
            ps.setInt(3, result.getDriveId());
            ps.setInt(4, result.getOverallScore());
            ps.setDouble(5, result.getSkillsScore());
            ps.setDouble(6, result.getKeywordsScore());
            ps.setDouble(7, result.getProjectsScore());
            ps.setDouble(8, result.getEducationScore());
            ps.setDouble(9, result.getCertificationsScore());
            ps.setDouble(10, result.getCompletenessScore());
            ps.setString(11, result.getMatchedKeywordsCsv());
            ps.setString(12, result.getMissingKeywordsCsv());
            ps.setString(13, result.getDetectedSkillsCsv());
            ps.setBoolean(14, result.isEligible());
            ps.setInt(15, result.getBorderlineUsed());
            ps.setString(16, result.getEligibilityReasons());
            ps.setTimestamp(17, Timestamp.valueOf(result.getAnalyzedAt() != null ? result.getAnalyzedAt() : LocalDateTime.now()));

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                result.setId(id);
                return id;
            }
            throw new DatabaseException("Failed to retrieve generated ATS result ID.");
        } catch (SQLException e) {
            throw new DatabaseException("Error creating ATS result record", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public void saveBreakdowns(int atsResultId, List<ATSScoreBreakdown> breakdowns) {
        if (breakdowns == null || breakdowns.isEmpty()) return;
        String sql = "INSERT INTO ats_score_breakdown (ats_result_id, category, max_score, achieved_score, details) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            for (ATSScoreBreakdown b : breakdowns) {
                ps.setInt(1, atsResultId);
                ps.setString(2, b.getCategory());
                ps.setDouble(3, b.getMaxScore());
                ps.setDouble(4, b.getAchievedScore());
                ps.setString(5, b.getDetails());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new DatabaseException("Error saving ATS breakdown items", e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<ATSResult> findAll() {
        String sql = "SELECT ar.*, s.full_name AS student_name, c.name AS company_name, pd.job_role " +
                "FROM ats_results ar " +
                "JOIN students s ON ar.student_id = s.id " +
                "JOIN placement_drives pd ON ar.drive_id = pd.id " +
                "JOIN companies c ON pd.company_id = c.id " +
                "ORDER BY ar.analyzed_at DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ATSResult> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToATSResult(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all ATS results", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public double getAverageScore() {
        String sql = "SELECT COALESCE(AVG(overall_score), 0.0) FROM ats_results";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0.0;
        } catch (SQLException e) {
            return 0.0;
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    private ATSResult mapResultSetToATSResult(ResultSet rs) throws SQLException {
        ATSResult ar = new ATSResult();
        ar.setId(rs.getInt("id"));
        ar.setStudentId(rs.getInt("student_id"));
        ar.setResumeId(rs.getInt("resume_id"));
        ar.setDriveId(rs.getInt("drive_id"));
        ar.setOverallScore(rs.getInt("overall_score"));
        ar.setSkillsScore(rs.getDouble("skills_score"));
        ar.setKeywordsScore(rs.getDouble("keywords_score"));
        ar.setProjectsScore(rs.getDouble("projects_score"));
        ar.setEducationScore(rs.getDouble("education_score"));
        ar.setCertificationsScore(rs.getDouble("certifications_score"));
        ar.setCompletenessScore(rs.getDouble("completeness_score"));

        ar.setMatchedKeywordsFromCsv(rs.getString("matched_keywords"));
        ar.setMissingKeywordsFromCsv(rs.getString("missing_keywords"));
        ar.setDetectedSkillsFromCsv(rs.getString("detected_skills"));

        ar.setEligible(rs.getBoolean("is_eligible"));
        ar.setBorderlineUsed(rs.getInt("borderline_used"));
        ar.setEligibilityReasons(rs.getString("eligibility_reasons"));

        Timestamp aa = rs.getTimestamp("analyzed_at");
        if (aa != null) ar.setAnalyzedAt(aa.toLocalDateTime());

        try { ar.setStudentName(rs.getString("student_name")); } catch (SQLException ignored) {}
        try { ar.setCompanyName(rs.getString("company_name")); } catch (SQLException ignored) {}
        try { ar.setJobRole(rs.getString("job_role")); } catch (SQLException ignored) {}

        return ar;
    }
}
