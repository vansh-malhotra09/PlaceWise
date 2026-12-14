package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.AdminSetting;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC Data Access Object for admin_settings table.
 */
public class AdminSettingsDAO extends BaseDAO {

    public String getValue(String key, String defaultValue) {
        String sql = "SELECT setting_value FROM admin_settings WHERE setting_key = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, key);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString(1);
            }
            return defaultValue;
        } catch (SQLException e) {
            return defaultValue;
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int getIntValue(String key, int defaultValue) {
        String val = getValue(key, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public boolean updateValue(String key, String value, Integer updatedBy) {
        String sql = "INSERT INTO admin_settings (setting_key, setting_value, updated_by, updated_at) " +
                "VALUES (?, ?, ?, NOW()) ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value), " +
                "updated_by = VALUES(updated_by), updated_at = NOW()";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, key);
            ps.setString(2, value);
            if (updatedBy != null && updatedBy > 0) {
                ps.setInt(3, updatedBy);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating setting: " + key, e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<AdminSetting> findAll() {
        String sql = "SELECT * FROM admin_settings ORDER BY setting_key ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<AdminSetting> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                AdminSetting s = new AdminSetting();
                s.setId(rs.getInt("id"));
                s.setSettingKey(rs.getString("setting_key"));
                s.setSettingValue(rs.getString("setting_value"));
                s.setDescription(rs.getString("description"));
                s.setUpdatedBy(rs.getInt("updated_by"));
                Timestamp uat = rs.getTimestamp("updated_at");
                if (uat != null) s.setUpdatedAt(uat.toLocalDateTime());
                list.add(s);
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving admin settings", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }
}
