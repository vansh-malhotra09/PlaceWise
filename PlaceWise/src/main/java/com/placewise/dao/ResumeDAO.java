package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.Resume;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for resumes table.
 */
public class ResumeDAO extends BaseDAO {

    public Optional<Resume> findById(int id) {
        String sql = "SELECT * FROM resumes WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToResume(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding resume by id: " + id, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public Optional<Resume> findCurrentByStudent(int studentId) {
        String sql = "SELECT * FROM resumes WHERE student_id = ? AND is_current = TRUE ORDER BY id DESC LIMIT 1";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToResume(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding current resume for student id: " + studentId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<Resume> findByStudent(int studentId) {
        String sql = "SELECT * FROM resumes WHERE student_id = ? ORDER BY version DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Resume> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToResume(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving resume history for student: " + studentId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int create(Resume resume) {
        String sql = "INSERT INTO resumes (student_id, file_name, file_path, file_type, file_size, " +
                "extracted_text, version, is_current, uploaded_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // Mark previous resumes as non-current
            String updateOld = "UPDATE resumes SET is_current = FALSE WHERE student_id = ?";
            try (PreparedStatement upd = conn.prepareStatement(updateOld)) {
                upd.setInt(1, resume.getStudentId());
                upd.executeUpdate();
            }

            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, resume.getStudentId());
            ps.setString(2, resume.getFileName());
            ps.setString(3, resume.getFilePath());
            ps.setString(4, resume.getFileType() != null ? resume.getFileType().name() : "PDF");
            ps.setLong(5, resume.getFileSize());
            ps.setString(6, resume.getExtractedText());
            ps.setInt(7, resume.getVersion());
            ps.setBoolean(8, true);
            ps.setTimestamp(9, Timestamp.valueOf(resume.getUploadedAt() != null ? resume.getUploadedAt() : LocalDateTime.now()));

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                resume.setId(id);
                conn.commit();
                return id;
            }
            throw new DatabaseException("Failed to retrieve generated resume ID.");
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new DatabaseException("Error creating resume record: " + resume.getFileName(), e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int getNextVersionNumber(int studentId) {
        String sql = "SELECT COALESCE(MAX(version), 0) + 1 FROM resumes WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 1;
        } catch (SQLException e) {
            return 1;
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    private Resume mapResultSetToResume(ResultSet rs) throws SQLException {
        Resume r = new Resume();
        r.setId(rs.getInt("id"));
        r.setStudentId(rs.getInt("student_id"));
        r.setFileName(rs.getString("file_name"));
        r.setFilePath(rs.getString("file_path"));

        String typeStr = rs.getString("file_type");
        if (typeStr != null) {
            try {
                r.setFileType(Resume.FileType.valueOf(typeStr));
            } catch (IllegalArgumentException e) {
                r.setFileType(Resume.FileType.PDF);
            }
        }

        r.setFileSize(rs.getLong("file_size"));
        r.setExtractedText(rs.getString("extracted_text"));
        r.setVersion(rs.getInt("version"));
        r.setCurrent(rs.getBoolean("is_current"));

        Timestamp uat = rs.getTimestamp("uploaded_at");
        if (uat != null) r.setUploadedAt(uat.toLocalDateTime());

        return r;
    }
}
