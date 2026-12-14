package com.placewise.service;

import com.placewise.dao.NotificationDAO;
import com.placewise.dao.StudentDAO;
import com.placewise.database.DatabaseConnection;
import com.placewise.exception.AuthorizationException;
import com.placewise.model.Notification;
import com.placewise.model.Student;
import com.placewise.security.SessionManager;
import com.placewise.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing user notifications and read receipt statuses.
 */
public class NotificationService {

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final MockDataStore mockStore = MockDataStore.getInstance();

    /**
     * Broadcasts a notification to all registered students. Administrator only.
     */
    public int broadcast(String title, String message, Notification.NotificationType type) {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can broadcast announcements.");
        }
        ValidationUtil.requireNonBlank(title, "title", "Announcement title cannot be empty.");
        ValidationUtil.requireNonBlank(message, "message", "Announcement body cannot be empty.");
        Notification.NotificationType safeType = type != null ? type : Notification.NotificationType.INFO;
        int count = 0;
        if (DatabaseConnection.getInstance().isAvailable()) {
            StudentDAO studentDAO = new StudentDAO();
            List<Student> students = studentDAO.findAll();
            for (Student s : students) {
                if (s.getUserId() > 0) {
                    notificationDAO.create(new Notification(s.getUserId(), title.trim(), message.trim(), safeType));
                    count++;
                }
            }
        } else {
            for (Student s : mockStore.students.values()) {
                if (s.getUserId() > 0) {
                    int nId = mockStore.nextNotifId();
                    Notification n = new Notification(s.getUserId(), title.trim(), message.trim(), safeType);
                    n.setId(nId);
                    mockStore.notifications.put(nId, n);
                    count++;
                }
            }
        }
        return count;
    }

    public List<Notification> getUserNotifications(int userId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return notificationDAO.findByUser(userId);
        }
        return mockStore.notifications.values().stream()
                .filter(n -> n.getUserId() == userId)
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());
    }

    public int getUnreadCount(int userId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return notificationDAO.countUnread(userId);
        }
        return (int) mockStore.notifications.values().stream()
                .filter(n -> n.getUserId() == userId && !n.isRead())
                .count();
    }

    public void markAsRead(int notificationId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            notificationDAO.markAsRead(notificationId);
        } else {
            Notification n = mockStore.notifications.get(notificationId);
            if (n != null) n.setRead(true);
        }
    }

    public void markAllAsRead(int userId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            notificationDAO.markAllAsRead(userId);
        } else {
            mockStore.notifications.values().stream()
                    .filter(n -> n.getUserId() == userId)
                    .forEach(n -> n.setRead(true));
        }
    }
}
