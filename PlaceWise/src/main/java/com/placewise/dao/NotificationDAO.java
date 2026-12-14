package com.placewise.dao;

import com.placewise.exception.DatabaseException;
import com.placewise.model.Notification;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for notifications table.
 */
public class NotificationDAO extends BaseDAO {

    public List<Notification> findByUser(int userId) {
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Notification> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToNotification(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving notifications for user: " + userId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public List<Notification> findUnreadByUser(int userId) {
        String sql = "SELECT * FROM notifications WHERE user_id = ? AND is_read = FALSE ORDER BY created_at DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Notification> list = new ArrayList<>();
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToNotification(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving unread notifications for user: " + userId, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int create(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, title, message, type, is_read, related_entity_type, related_entity_id, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, notification.getUserId());
            ps.setString(2, notification.getTitle());
            ps.setString(3, notification.getMessage());
            ps.setString(4, notification.getType() != null ? notification.getType().name() : Notification.NotificationType.INFO.name());
            ps.setBoolean(5, notification.isRead());
            ps.setString(6, notification.getRelatedEntityType());
            if (notification.getRelatedEntityId() > 0) {
                ps.setInt(7, notification.getRelatedEntityId());
            } else {
                ps.setNull(7, Types.INTEGER);
            }
            ps.setTimestamp(8, Timestamp.valueOf(notification.getCreatedAt() != null ? notification.getCreatedAt() : LocalDateTime.now()));

            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                notification.setId(id);
                return id;
            }
            throw new DatabaseException("Failed to retrieve generated notification ID.");
        } catch (SQLException e) {
            throw new DatabaseException("Error creating notification", e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public boolean markAsRead(int notificationId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, notificationId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error marking notification as read: " + notificationId, e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public boolean markAllAsRead(int userId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error marking all notifications as read for user: " + userId, e);
        } finally {
            closeQuietly(ps);
            releaseConnection(conn);
        }
    }

    public int countUnread(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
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

    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id"));
        n.setUserId(rs.getInt("user_id"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));

        String typeStr = rs.getString("type");
        if (typeStr != null) {
            try {
                n.setType(Notification.NotificationType.valueOf(typeStr));
            } catch (IllegalArgumentException e) {
                n.setType(Notification.NotificationType.INFO);
            }
        }

        n.setRead(rs.getBoolean("is_read"));
        n.setRelatedEntityType(rs.getString("related_entity_type"));
        n.setRelatedEntityId(rs.getInt("related_entity_id"));

        Timestamp cat = rs.getTimestamp("created_at");
        if (cat != null) n.setCreatedAt(cat.toLocalDateTime());

        return n;
    }
}
