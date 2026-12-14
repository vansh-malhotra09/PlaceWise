package com.placewise.security;

import com.placewise.model.Role;
import com.placewise.model.Student;
import com.placewise.model.User;

import javax.swing.*;
import java.time.LocalDateTime;

/**
 * Singleton session manager that tracks the currently logged-in user
 * and their associated student profile.
 *
 * <p>Security features added:
 * <ul>
 *   <li>Auto-logout after 15 minutes of UI inactivity via a Swing timer.</li>
 *   <li>{@link #updateActivity()} must be called on user interactions (mouse, keyboard).</li>
 * </ul>
 * </p>
 */
public class SessionManager {

    /** Inactivity timeout: 15 minutes (in milliseconds). */
    private static final int INACTIVITY_TIMEOUT_MS = 15 * 60 * 1000;

    // ─── Singleton ───────────────────────────────────────────────────────────────
    private static SessionManager instance;

    private User currentUser;
    private Student currentStudent;
    private boolean loggedIn;

    /** Timestamp of the last recorded user activity (mouse or keyboard). */
    private long lastActivityMs = System.currentTimeMillis();

    /** Swing timer that fires every minute to check for inactivity. */
    private Timer inactivityTimer;

    /** Optional callback to run when the session expires (e.g. show login screen). */
    private Runnable onSessionExpired;

    // ─── Singleton Access ────────────────────────────────────────────────────────

    private SessionManager() {}

    /**
     * Returns the singleton instance of SessionManager.
     *
     * @return the SessionManager instance
     */
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // ─── Session Lifecycle ───────────────────────────────────────────────────────

    /**
     * Logs in a user and starts the inactivity timer.
     *
     * @param user the user to log in
     */
    public void login(User user) {
        this.currentUser = user;
        this.loggedIn    = true;
        this.lastActivityMs = System.currentTimeMillis();
        startInactivityTimer();
    }

    /**
     * Sets the current student profile for the session.
     *
     * @param student the student profile
     */
    public void setCurrentStudent(Student student) {
        this.currentStudent = student;
    }

    /**
     * Logs out the current user and clears all session data.
     * Also stops the inactivity timer.
     */
    public void logout() {
        stopInactivityTimer();
        this.currentUser    = null;
        this.currentStudent = null;
        this.loggedIn       = false;
    }

    /**
     * Registers a callback to be invoked when the session expires due to inactivity.
     * Typically used by MainFrame to redirect back to the login screen.
     *
     * @param callback the Runnable to call on session expiry
     */
    public void setOnSessionExpired(Runnable callback) {
        this.onSessionExpired = callback;
    }

    /**
     * Records that the user is active right now.
     * Call this from AWTEventListener (mouse/keyboard events) in the main frame.
     */
    public void updateActivity() {
        this.lastActivityMs = System.currentTimeMillis();
    }

    // ─── Role Checks ─────────────────────────────────────────────────────────────

    public User getCurrentUser()       { return currentUser; }
    public Student getCurrentStudent() { return currentStudent; }
    public boolean isLoggedIn()        { return loggedIn; }

    /**
     * Checks if the current user has admin role.
     *
     * @return true if logged in and user is admin
     */
    public boolean isAdmin() {
        return loggedIn && currentUser != null && currentUser.getRole() == Role.ADMIN;
    }

    /**
     * Checks if the current user has student role.
     *
     * @return true if logged in and user is student
     */
    public boolean isStudent() {
        return loggedIn && currentUser != null && currentUser.getRole() == Role.STUDENT;
    }

    /**
     * Returns the current user's ID, or -1 if no user is logged in.
     *
     * @return user ID or -1
     */
    public int getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : -1;
    }

    /**
     * Returns the current student's ID, or -1 if no student is set.
     *
     * @return student ID or -1
     */
    public int getCurrentStudentId() {
        return currentStudent != null ? currentStudent.getId() : -1;
    }

    // ─── Inactivity Timer ────────────────────────────────────────────────────────

    /**
     * Starts (or restarts) the inactivity timer.
     * Checks every 60 seconds whether the last activity exceeded the timeout.
     */
    private void startInactivityTimer() {
        stopInactivityTimer(); // avoid duplicate timers
        inactivityTimer = new Timer(60_000, e -> checkInactivity());
        inactivityTimer.setRepeats(true);
        inactivityTimer.start();
    }

    private void stopInactivityTimer() {
        if (inactivityTimer != null) {
            inactivityTimer.stop();
            inactivityTimer = null;
        }
    }

    /**
     * Checks if the inactivity timeout has been exceeded.
     * If so, logs the user out and fires the expiry callback on the EDT.
     */
    private void checkInactivity() {
        if (!loggedIn) return;
        long elapsed = System.currentTimeMillis() - lastActivityMs;
        if (elapsed >= INACTIVITY_TIMEOUT_MS) {
            SwingUtilities.invokeLater(() -> {
                logout();
                if (onSessionExpired != null) {
                    onSessionExpired.run();
                }
            });
        }
    }
}
