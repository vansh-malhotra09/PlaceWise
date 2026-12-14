package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.ResumeSuggestion;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for resume_suggestions table.
 */
public class ResumeSuggestionDAO extends BaseDAO {

    public List<ResumeSuggestion> findByATSResult(int atsResultId) {
        String sql = "SELECT * FROM resume_suggestions WHERE ats_result_id = ? ORDER BY priority ASC, id ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ResumeSuggestion> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, atsResultId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToSuggestion(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving suggestions for ATS result: " + atsResultId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<ResumeSuggestion> findByStudent(int studentId) {
        String sql = "SELECT * FROM resume_suggestions WHERE student_id = ? ORDER BY created_at DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ResumeSuggestion> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToSuggestion(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving suggestions for student: " + studentId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public void createBatch(int atsResultId, int studentId, List<ResumeSuggestion> suggestions) {
        if (suggestions == null || suggestions.isEmpty()) return;
        String sql = "INSERT INTO resume_suggestions (ats_result_id, student_id, category, suggestion, priority, is_completed, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            for (ResumeSuggestion s : suggestions) {
                ps.setInt(1, atsResultId);
                ps.setInt(2, studentId);
                ps.setString(3, s.getCategory() != null ? s.getCategory().name() : ResumeSuggestion.SuggestionCategory.SKILLS.name());
                ps.setString(4, s.getSuggestion());
                ps.setString(5, s.getPriority() != null ? s.getPriority().name() : ResumeSuggestion.Priority.MEDIUM.name());
                ps.setBoolean(6, s.isCompleted());
                ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new DatabaseException("Error creating batch suggestions", e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public boolean markCompleted(int suggestionId, boolean completed) {
        String sql = "UPDATE resume_suggestions SET is_completed = ?, completed_at = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setBoolean(1, completed);
            ps.setTimestamp(2, completed ? Timestamp.valueOf(LocalDateTime.now()) : null);
            ps.setInt(3, suggestionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating suggestion completion status: " + suggestionId, e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    private ResumeSuggestion mapResultSetToSuggestion(ResultSet rs) throws SQLException {
        ResumeSuggestion s = new ResumeSuggestion();
        s.setId(rs.getInt("id"));
        s.setAtsResultId(rs.getInt("ats_result_id"));
        s.setStudentId(rs.getInt("student_id"));

        String catStr = rs.getString("category");
        if (catStr != null) {
            try {
                s.setCategory(ResumeSuggestion.SuggestionCategory.valueOf(catStr));
            } catch (IllegalArgumentException e) {
                s.setCategory(ResumeSuggestion.SuggestionCategory.SKILLS);
            }
        }

        s.setSuggestion(rs.getString("suggestion"));

        String priStr = rs.getString("priority");
        if (priStr != null) {
            try {
                s.setPriority(ResumeSuggestion.Priority.valueOf(priStr));
            } catch (IllegalArgumentException e) {
                s.setPriority(ResumeSuggestion.Priority.MEDIUM);
            }
        }

        s.setCompleted(rs.getBoolean("is_completed"));

        Timestamp compAt = rs.getTimestamp("completed_at");
        if (compAt != null) s.setCompletedAt(compAt.toLocalDateTime());

        Timestamp cat = rs.getTimestamp("created_at");
        if (cat != null) s.setCreatedAt(cat.toLocalDateTime());

        return s;
    }
}
