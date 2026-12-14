package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.Company;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for companies table.
 */
public class CompanyDAO extends BaseDAO {

    public Optional<Company> findById(int id) {
        String sql = "SELECT * FROM companies WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToCompany(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding company by id: " + id, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<Company> findAll() {
        String sql = "SELECT * FROM companies ORDER BY name ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Company> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToCompany(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving companies", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<Company> findActive() {
        String sql = "SELECT * FROM companies WHERE is_active = TRUE ORDER BY name ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Company> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToCompany(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving active companies", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int create(Company company) {
        String sql = "INSERT INTO companies (name, industry, website, logo_path, description, headquarters, is_active, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, company.getName());
            ps.setString(2, company.getIndustry());
            ps.setString(3, company.getWebsite());
            ps.setString(4, company.getLogoPath());
            ps.setString(5, company.getDescription());
            ps.setString(6, company.getHeadquarters());
            ps.setBoolean(7, company.isActive());
            ps.setTimestamp(8, Timestamp.valueOf(company.getCreatedAt() != null ? company.getCreatedAt() : LocalDateTime.now()));
            ps.setTimestamp(9, Timestamp.valueOf(company.getUpdatedAt() != null ? company.getUpdatedAt() : LocalDateTime.now()));

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                company.setId(id);
                return id;
            }
            throw new DatabaseException("Failed to retrieve generated company ID.");
        } catch (SQLException e) {
            throw new DatabaseException("Error creating company: " + company.getName(), e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public boolean update(Company company) {
        String sql = "UPDATE companies SET name = ?, industry = ?, website = ?, logo_path = ?, description = ?, " +
                "headquarters = ?, is_active = ?, updated_at = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, company.getName());
            ps.setString(2, company.getIndustry());
            ps.setString(3, company.getWebsite());
            ps.setString(4, company.getLogoPath());
            ps.setString(5, company.getDescription());
            ps.setString(6, company.getHeadquarters());
            ps.setBoolean(7, company.isActive());
            ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(9, company.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating company: " + company.getId(), e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM companies";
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
            throw new DatabaseException("Error counting companies", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    private Company mapResultSetToCompany(ResultSet rs) throws SQLException {
        Company c = new Company();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setIndustry(rs.getString("industry"));
        c.setWebsite(rs.getString("website"));
        c.setLogoPath(rs.getString("logo_path"));
        c.setDescription(rs.getString("description"));
        c.setHeadquarters(rs.getString("headquarters"));
        c.setActive(rs.getBoolean("is_active"));

        Timestamp cat = rs.getTimestamp("created_at");
        if (cat != null) c.setCreatedAt(cat.toLocalDateTime());

        Timestamp uat = rs.getTimestamp("updated_at");
        if (uat != null) c.setUpdatedAt(uat.toLocalDateTime());

        return c;
    }
}
