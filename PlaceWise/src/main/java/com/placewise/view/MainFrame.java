package com.placewise.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.placewise.config.AppConfig;
import com.placewise.security.SessionManager;
import com.placewise.util.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.AWTEventListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

/**
 * Main application window frame managing high-level screen navigation (Login, Student, Admin).
 *
 * <p>Also installs a global AWT event listener that resets the inactivity timer
 * on any mouse or keyboard event, enabling the 15-minute auto-logout feature.</p>
 */
public class MainFrame extends JFrame {

    private final CardLayout rootCardLayout;
    private final JPanel rootPanel;

    private LoginView loginView;
    private StudentDashboardView studentDashboardView;
    private AdminDashboardView adminDashboardView;

    public MainFrame() {
        setTitle(AppConfig.APP_NAME + " - " + AppConfig.APP_TAGLINE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);

        // Application icon for Windows taskbar and title bar
        setIconImage(com.placewise.view.components.PlaceWiseLogo.createImage(64, 64));

        // Modern title bar styling where FlatLaf supports it
        getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_BACKGROUND, new Color(15, 23, 42));
        getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_FOREGROUND, Color.WHITE);

        rootCardLayout = new CardLayout();
        rootPanel      = new JPanel(rootCardLayout);

        // Build login view first
        loginView = new LoginView(this);
        rootPanel.add(loginView, "LOGIN");

        add(rootPanel, BorderLayout.CENTER);

        // Register auto-logout callback: when the session expires, go back to login
        SessionManager.getInstance().setOnSessionExpired(this::showLogin);

        // Install global AWT listener to reset inactivity timer on mouse/keyboard events
        installActivityListener();

        showLogin();
    }

    // ─── Navigation ───────────────────────────────────────────────────────────────

    public void showLogin() {
        rootCardLayout.show(rootPanel, "LOGIN");
    }

    public void showStudentDashboard() {
        // Re-instantiate so fresh student data is loaded on each login
        studentDashboardView = new StudentDashboardView(this);
        rootPanel.add(studentDashboardView, "STUDENT");
        rootCardLayout.show(rootPanel, "STUDENT");
    }

    public void showAdminDashboard() {
        adminDashboardView = new AdminDashboardView(this);
        rootPanel.add(adminDashboardView, "ADMIN");
        rootCardLayout.show(rootPanel, "ADMIN");
    }

    // ─── Activity Listener ────────────────────────────────────────────────────────

    /**
     * Installs a global AWT event listener that updates the session's last-activity
     * timestamp on every mouse move, click, or key press.
     * This feeds the 15-minute inactivity auto-logout in SessionManager.
     */
    private void installActivityListener() {
        AWTEventListener activityListener = event -> {
            if (SessionManager.getInstance().isLoggedIn()) {
                SessionManager.getInstance().updateActivity();
            }
        };
        // Listen for mouse events and keyboard events
        Toolkit.getDefaultToolkit().addAWTEventListener(
                activityListener,
                AWTEvent.MOUSE_EVENT_MASK
                | AWTEvent.MOUSE_MOTION_EVENT_MASK
                | AWTEvent.KEY_EVENT_MASK
        );
    }
}
