package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.Student;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for students table.
 */
public class StudentDAO extends BaseDAO {

    public Optional<Student> findById(int id) {
        String sql = "SELECT s.*, u.email FROM students s JOIN users u ON s.user_id = u.id WHERE s.id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToStudent(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding student by id: " + id, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public Optional<Student> findByUserId(int userId) {
        String sql = "SELECT s.*, u.email FROM students s JOIN users u ON s.user_id = u.id WHERE s.user_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToStudent(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding student by userId: " + userId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int create(Student student) {
        String sql = "INSERT INTO students (user_id, full_name, registration_number, phone, university, " +
                "branch, graduation_year, cgpa, active_backlogs, technical_skills, projects, certifications, " +
                "profile_picture_path, profile_completion, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, student.getUserId());
            ps.setString(2, student.getFullName());
            ps.setString(3, student.getRegistrationNumber());
            ps.setString(4, student.getPhone());
            ps.setString(5, student.getUniversity());
            ps.setString(6, student.getBranch());
            ps.setInt(7, student.getGraduationYear());
            ps.setDouble(8, student.getCgpa());
            ps.setInt(9, student.getActiveBacklogs());
            ps.setString(10, student.getTechnicalSkills());
            ps.setString(11, student.getProjects());
            ps.setString(12, student.getCertifications());
            ps.setString(13, student.getProfilePicturePath());
            ps.setInt(14, student.getProfileCompletion());
            ps.setTimestamp(15, Timestamp.valueOf(student.getCreatedAt() != null ? student.getCreatedAt() : LocalDateTime.now()));
            ps.setTimestamp(16, Timestamp.valueOf(student.getUpdatedAt() != null ? student.getUpdatedAt() : LocalDateTime.now()));

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                student.setId(id);
                return id;
            }
            throw new DatabaseException("Failed to retrieve generated student ID.");
        } catch (SQLException e) {
            throw new DatabaseException("Error creating student profile: " + student.getFullName(), e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public boolean update(Student student) {
        String sql = "UPDATE students SET full_name = ?, registration_number = ?, phone = ?, " +
                "university = ?, branch = ?, graduation_year = ?, cgpa = ?, active_backlogs = ?, " +
                "technical_skills = ?, projects = ?, certifications = ?, profile_picture_path = ?, " +
                "profile_completion = ?, updated_at = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, student.getFullName());
            ps.setString(2, student.getRegistrationNumber());
            ps.setString(3, student.getPhone());
            ps.setString(4, student.getUniversity());
            ps.setString(5, student.getBranch());
            ps.setInt(6, student.getGraduationYear());
            ps.setDouble(7, student.getCgpa());
            ps.setInt(8, student.getActiveBacklogs());
            ps.setString(9, student.getTechnicalSkills());
            ps.setString(10, student.getProjects());
            ps.setString(11, student.getCertifications());
            ps.setString(12, student.getProfilePicturePath());
            ps.setInt(13, student.calculateProfileCompletion());
            ps.setTimestamp(14, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(15, student.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating student profile id: " + student.getId(), e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<Student> findAll() {
        String sql = "SELECT s.*, u.email FROM students s JOIN users u ON s.user_id = u.id ORDER BY s.id ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Student> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToStudent(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving students", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<Student> search(String keyword) {
        String sql = "SELECT s.*, u.email FROM students s JOIN users u ON s.user_id = u.id " +
                "WHERE s.full_name LIKE ? OR s.registration_number LIKE ? OR s.branch LIKE ? OR u.email LIKE ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Student> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            String term = "%" + keyword + "%";
            ps.setString(1, term);
            ps.setString(2, term);
            ps.setString(3, term);
            ps.setString(4, term);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToStudent(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error searching students with keyword: " + keyword, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM students";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error counting students", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setUserId(rs.getInt("user_id"));
        s.setFullName(rs.getString("full_name"));
        s.setRegistrationNumber(rs.getString("registration_number"));
        s.setPhone(rs.getString("phone"));
        s.setUniversity(rs.getString("university"));
        s.setBranch(rs.getString("branch"));
        s.setGraduationYear(rs.getInt("graduation_year"));
        s.setCgpa(rs.getDouble("cgpa"));
        s.setActiveBacklogs(rs.getInt("active_backlogs"));
        s.setTechnicalSkills(rs.getString("technical_skills"));
        s.setProjects(rs.getString("projects"));
        s.setCertifications(rs.getString("certifications"));
        s.setProfilePicturePath(rs.getString("profile_picture_path"));
        s.setProfileCompletion(rs.getInt("profile_completion"));

        Timestamp cat = rs.getTimestamp("created_at");
        if (cat != null) s.setCreatedAt(cat.toLocalDateTime());

        Timestamp uat = rs.getTimestamp("updated_at");
        if (uat != null) s.setUpdatedAt(uat.toLocalDateTime());

        try {
            s.setEmail(rs.getString("email"));
        } catch (SQLException ignored) {
        }

        return s;
    }
}
