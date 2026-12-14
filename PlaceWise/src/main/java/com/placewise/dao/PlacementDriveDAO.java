package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.DriveStatus;
import com.placewise.model.PlacementDrive;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for placement_drives table and associated skills/keywords.
 */
public class PlacementDriveDAO extends BaseDAO {

    public Optional<PlacementDrive> findById(int id) {
        String sql = "SELECT pd.*, c.name AS company_name FROM placement_drives pd " +
                "JOIN companies c ON pd.company_id = c.id WHERE pd.id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                PlacementDrive drive = mapResultSetToDrive(rs);
                drive.setRequiredSkills(getRequiredSkills(conn, drive.getId()));
                drive.setRequiredKeywords(getRequiredKeywords(conn, drive.getId()));
                return Optional.of(drive);
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding placement drive by id: " + id, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<PlacementDrive> findAll() {
        String sql = "SELECT pd.*, c.name AS company_name FROM placement_drives pd " +
                "JOIN companies c ON pd.company_id = c.id ORDER BY pd.id DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<PlacementDrive> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                PlacementDrive drive = mapResultSetToDrive(rs);
                drive.setRequiredSkills(getRequiredSkills(conn, drive.getId()));
                drive.setRequiredKeywords(getRequiredKeywords(conn, drive.getId()));
                list.add(drive);
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all placement drives", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<PlacementDrive> findActive() {
        String sql = "SELECT pd.*, c.name AS company_name FROM placement_drives pd " +
                "JOIN companies c ON pd.company_id = c.id WHERE pd.is_active = TRUE ORDER BY pd.application_deadline ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<PlacementDrive> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                PlacementDrive drive = mapResultSetToDrive(rs);
                drive.setRequiredSkills(getRequiredSkills(conn, drive.getId()));
                drive.setRequiredKeywords(getRequiredKeywords(conn, drive.getId()));
                list.add(drive);
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving active placement drives", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int create(PlacementDrive drive) {
        String sql = "INSERT INTO placement_drives (company_id, job_role, job_description, package_lpa, " +
                "job_location, min_cgpa, max_backlogs, eligible_branches, graduation_year, ats_min_score, " +
                "application_deadline, max_positions, drive_date, is_active, status, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, drive.getCompanyId());
            ps.setString(2, drive.getJobRole());
            ps.setString(3, drive.getJobDescription());
            ps.setDouble(4, drive.getPackageLpa());
            ps.setString(5, drive.getJobLocation());
            ps.setDouble(6, drive.getMinCgpa());
            ps.setInt(7, drive.getMaxBacklogs());
            ps.setString(8, drive.getEligibleBranches());
            ps.setInt(9, drive.getGraduationYear());
            ps.setInt(10, drive.getAtsMinScore());
            ps.setTimestamp(11, drive.getApplicationDeadline() != null ? Timestamp.valueOf(drive.getApplicationDeadline()) : null);
            ps.setInt(12, drive.getMaxPositions());
            ps.setTimestamp(13, drive.getDriveDate() != null ? Timestamp.valueOf(drive.getDriveDate()) : null);
            ps.setBoolean(14, drive.isActive());
            ps.setString(15, drive.getStatus() != null ? drive.getStatus().name() : DriveStatus.UPCOMING.name());
            ps.setTimestamp(16, Timestamp.valueOf(LocalDateTime.now()));
            ps.setTimestamp(17, Timestamp.valueOf(LocalDateTime.now()));

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                drive.setId(id);

                // Save required keywords
                if (drive.getRequiredKeywords() != null) {
                    saveKeywords(conn, id, drive.getRequiredKeywords());
                }

                conn.commit();
                return id;
            }
            throw new DatabaseException("Failed to retrieve generated placement drive ID.");
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new DatabaseException("Error creating placement drive: " + drive.getJobRole(), e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public boolean update(PlacementDrive drive) {
        String sql = "UPDATE placement_drives SET company_id = ?, job_role = ?, job_description = ?, " +
                "package_lpa = ?, job_location = ?, min_cgpa = ?, max_backlogs = ?, eligible_branches = ?, " +
                "graduation_year = ?, ats_min_score = ?, application_deadline = ?, max_positions = ?, " +
                "drive_date = ?, is_active = ?, status = ?, updated_at = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            ps = conn.prepareStatement(sql);
            ps.setInt(1, drive.getCompanyId());
            ps.setString(2, drive.getJobRole());
            ps.setString(3, drive.getJobDescription());
            ps.setDouble(4, drive.getPackageLpa());
            ps.setString(5, drive.getJobLocation());
            ps.setDouble(6, drive.getMinCgpa());
            ps.setInt(7, drive.getMaxBacklogs());
            ps.setString(8, drive.getEligibleBranches());
            ps.setInt(9, drive.getGraduationYear());
            ps.setInt(10, drive.getAtsMinScore());
            ps.setTimestamp(11, drive.getApplicationDeadline() != null ? Timestamp.valueOf(drive.getApplicationDeadline()) : null);
            ps.setInt(12, drive.getMaxPositions());
            ps.setTimestamp(13, drive.getDriveDate() != null ? Timestamp.valueOf(drive.getDriveDate()) : null);
            ps.setBoolean(14, drive.isActive());
            ps.setString(15, drive.getStatus() != null ? drive.getStatus().name() : DriveStatus.UPCOMING.name());
            ps.setTimestamp(16, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(17, drive.getId());

            int updated = ps.executeUpdate();
            if (drive.getRequiredKeywords() != null) {
                clearKeywords(conn, drive.getId());
                saveKeywords(conn, drive.getId(), drive.getRequiredKeywords());
            }

            conn.commit();
            return updated > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new DatabaseException("Error updating placement drive id: " + drive.getId(), e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM placement_drives";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error counting drives", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int countActive() {
        String sql = "SELECT COUNT(*) FROM placement_drives WHERE is_active = TRUE";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error counting active drives", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    private List<String> getRequiredSkills(Connection conn, int driveId) {
        String sql = "SELECT s.name FROM drive_skills ds JOIN skills s ON ds.skill_id = s.id WHERE ds.drive_id = ?";
        List<String> skills = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driveId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skills.add(rs.getString("name"));
                }
            }
        } catch (SQLException ignored) {
        }
        return skills;
    }

    private List<String> getRequiredKeywords(Connection conn, int driveId) {
        String sql = "SELECT keyword FROM drive_keywords WHERE drive_id = ?";
        List<String> keywords = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driveId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    keywords.add(rs.getString("keyword"));
                }
            }
        } catch (SQLException ignored) {
        }
        return keywords;
    }

    private void saveKeywords(Connection conn, int driveId, List<String> keywords) throws SQLException {
        String sql = "INSERT INTO drive_keywords (drive_id, keyword) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String kw : keywords) {
                ps.setInt(1, driveId);
                ps.setString(2, kw);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void clearKeywords(Connection conn, int driveId) throws SQLException {
        String sql = "DELETE FROM drive_keywords WHERE drive_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driveId);
            ps.executeUpdate();
        }
    }

    private PlacementDrive mapResultSetToDrive(ResultSet rs) throws SQLException {
        PlacementDrive d = new PlacementDrive();
        d.setId(rs.getInt("id"));
        d.setCompanyId(rs.getInt("company_id"));
        try {
            d.setCompanyName(rs.getString("company_name"));
        } catch (SQLException ignored) {
        }
        d.setJobRole(rs.getString("job_role"));
        d.setJobDescription(rs.getString("job_description"));
        d.setPackageLpa(rs.getDouble("package_lpa"));
        d.setJobLocation(rs.getString("job_location"));
        d.setMinCgpa(rs.getDouble("min_cgpa"));
        d.setMaxBacklogs(rs.getInt("max_backlogs"));
        d.setEligibleBranches(rs.getString("eligible_branches"));
        d.setGraduationYear(rs.getInt("graduation_year"));
        d.setAtsMinScore(rs.getInt("ats_min_score"));

        Timestamp ad = rs.getTimestamp("application_deadline");
        if (ad != null) d.setApplicationDeadline(ad.toLocalDateTime());

        d.setMaxPositions(rs.getInt("max_positions"));

        Timestamp dd = rs.getTimestamp("drive_date");
        if (dd != null) d.setDriveDate(dd.toLocalDateTime());

        d.setActive(rs.getBoolean("is_active"));

        String st = rs.getString("status");
        if (st != null) {
            try {
                d.setStatus(DriveStatus.valueOf(st));
            } catch (IllegalArgumentException e) {
                d.setStatus(DriveStatus.UPCOMING);
            }
        }

        Timestamp cat = rs.getTimestamp("created_at");
        if (cat != null) d.setCreatedAt(cat.toLocalDateTime());

        Timestamp uat = rs.getTimestamp("updated_at");
        if (uat != null) d.setUpdatedAt(uat.toLocalDateTime());

        return d;
    }
}
