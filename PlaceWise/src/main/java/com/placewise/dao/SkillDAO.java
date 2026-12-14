package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.ProficiencyLevel;
import com.placewise.model.Skill;
import com.placewise.model.StudentSkill;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for skills and student_skills tables.
 */
public class SkillDAO extends BaseDAO {

    public List<Skill> findAll() {
        String sql = "SELECT * FROM skills ORDER BY name ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Skill> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Skill s = new Skill();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setCategory(rs.getString("category"));
                list.add(s);
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving skills", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<StudentSkill> findByStudent(int studentId) {
        String sql = "SELECT ss.*, s.name AS skill_name FROM student_skills ss " +
                "JOIN skills s ON ss.skill_id = s.id WHERE ss.student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<StudentSkill> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                StudentSkill ss = new StudentSkill();
                ss.setId(rs.getInt("id"));
                ss.setStudentId(rs.getInt("student_id"));
                ss.setSkillId(rs.getInt("skill_id"));
                ss.setSkillName(rs.getString("skill_name"));

                String prof = rs.getString("proficiency_level");
                if (prof != null) {
                    try {
                        ss.setProficiencyLevel(ProficiencyLevel.valueOf(prof));
                    } catch (IllegalArgumentException e) {
                        ss.setProficiencyLevel(ProficiencyLevel.INTERMEDIATE);
                    }
                }
                list.add(ss);
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving skills for student: " + studentId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public void addStudentSkill(int studentId, int skillId, ProficiencyLevel level) {
        String sql = "INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE proficiency_level = VALUES(proficiency_level)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, skillId);
            ps.setString(3, level != null ? level.name() : ProficiencyLevel.INTERMEDIATE.name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error saving student skill", e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public void clearStudentSkills(int studentId) {
        String sql = "DELETE FROM student_skills WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error clearing student skills: " + studentId, e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }
}
