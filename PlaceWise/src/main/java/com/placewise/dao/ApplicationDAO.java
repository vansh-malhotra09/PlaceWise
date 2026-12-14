package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.Application;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for applications table.
 */
public class ApplicationDAO extends BaseDAO {

    public Optional<Application> findById(int id) {
        String sql = "SELECT a.*, s.full_name AS student_name, c.name AS company_name, pd.job_role, " +
                "pd.package_lpa, ar.overall_score AS ats_score " +
                "FROM applications a " +
                "JOIN students s ON a.student_id = s.id " +
                "JOIN placement_drives pd ON a.drive_id = pd.id " +
                "JOIN companies c ON pd.company_id = c.id " +
                "LEFT JOIN ats_results ar ON a.ats_result_id = ar.id " +
                "WHERE a.id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToApplication(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding application by id: " + id, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<Application> findByStudent(int studentId) {
        String sql = "SELECT a.*, s.full_name AS student_name, c.name AS company_name, pd.job_role, " +
                "pd.package_lpa, ar.overall_score AS ats_score " +
                "FROM applications a " +
                "JOIN students s ON a.student_id = s.id " +
                "JOIN placement_drives pd ON a.drive_id = pd.id " +
                "JOIN companies c ON pd.company_id = c.id " +
                "LEFT JOIN ats_results ar ON a.ats_result_id = ar.id " +
                "WHERE a.student_id = ? ORDER BY a.applied_at DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Application> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToApplication(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving applications for student: " + studentId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<Application> findAll() {
        String sql = "SELECT a.*, s.full_name AS student_name, c.name AS company_name, pd.job_role, " +
                "pd.package_lpa, ar.overall_score AS ats_score " +
                "FROM applications a " +
                "JOIN students s ON a.student_id = s.id " +
                "JOIN placement_drives pd ON a.drive_id = pd.id " +
                "JOIN companies c ON pd.company_id = c.id " +
                "LEFT JOIN ats_results ar ON a.ats_result_id = ar.id " +
                "ORDER BY a.applied_at DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Application> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToApplication(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all applications", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public boolean existsByStudentAndDrive(int studentId, int driveId) {
        String sql = "SELECT COUNT(*) FROM applications WHERE student_id = ? AND drive_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, driveId);
            rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error checking existing application", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int create(Application application) {
        String sql = "INSERT INTO applications (student_id, drive_id, ats_result_id, status, applied_at, " +
                "interview_date, remarks, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, application.getStudentId());
            ps.setInt(2, application.getDriveId());
            if (application.getAtsResultId() > 0) {
                ps.setInt(3, application.getAtsResultId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, application.getStatus() != null ? application.getStatus().name() : Application.ApplicationStatus.APPLIED.name());
            ps.setTimestamp(5, Timestamp.valueOf(application.getAppliedAt() != null ? application.getAppliedAt() : LocalDateTime.now()));
            ps.setTimestamp(6, application.getInterviewDate() != null ? Timestamp.valueOf(application.getInterviewDate()) : null);
            ps.setString(7, application.getRemarks());
            ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                application.setId(id);
                return id;
            }
            throw new DatabaseException("Failed to retrieve generated application ID.");
        } catch (SQLException e) {
            throw new DatabaseException("Error creating application", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public boolean updateStatus(int applicationId, Application.ApplicationStatus newStatus, String remarks) {
        String sql = "UPDATE applications SET status = ?, remarks = ?, updated_at = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, newStatus.name());
            ps.setString(2, remarks);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(4, applicationId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating status for application: " + applicationId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public boolean scheduleInterview(int applicationId, LocalDateTime interviewDate, String remarks) {
        String sql = "UPDATE applications SET status = 'INTERVIEW_SCHEDULED', interview_date = ?, remarks = ?, updated_at = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setTimestamp(1, Timestamp.valueOf(interviewDate));
            ps.setString(2, remarks);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(4, applicationId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error scheduling interview for application: " + applicationId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM applications";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            return 0;
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int countByStatus(Application.ApplicationStatus status) {
        String sql = "SELECT COUNT(*) FROM applications WHERE status = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status.name());
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            return 0;
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    private static final ResultSet rs = null;

    private Application mapResultSetToApplication(ResultSet rs) throws SQLException {
        Application a = new Application();
        a.setId(rs.getInt("id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setDriveId(rs.getInt("drive_id"));
        a.setAtsResultId(rs.getInt("ats_result_id"));

        String stStr = rs.getString("status");
        if (stStr != null) {
            try {
                a.setStatus(Application.ApplicationStatus.valueOf(stStr));
            } catch (IllegalArgumentException e) {
                a.setStatus(Application.ApplicationStatus.APPLIED);
            }
        }

        Timestamp appAt = rs.getTimestamp("applied_at");
        if (appAt != null) a.setAppliedAt(appAt.toLocalDateTime());

        Timestamp intDate = rs.getTimestamp("interview_date");
        if (intDate != null) a.setInterviewDate(intDate.toLocalDateTime());

        a.setRemarks(rs.getString("remarks"));

        Timestamp upAt = rs.getTimestamp("updated_at");
        if (upAt != null) a.setUpdatedAt(upAt.toLocalDateTime());

        try { a.setStudentName(rs.getString("student_name")); } catch (SQLException ignored) {}
        try { a.setCompanyName(rs.getString("company_name")); } catch (SQLException ignored) {}
        try { a.setJobRole(rs.getString("job_role")); } catch (SQLException ignored) {}
        try { a.setPackageLpa(rs.getDouble("package_lpa")); } catch (SQLException ignored) {}
        try { a.setAtsScore(rs.getInt("ats_score")); } catch (SQLException ignored) {}

        return a;
    }
}
