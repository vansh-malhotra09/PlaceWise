package com.placewise;

import com.placewise.config.AppConfig;
import com.placewise.database.DatabaseConnection;
import com.placewise.util.ThemeManager;
import com.placewise.view.MainFrame;

import javax.swing.*;
import java.util.logging.Logger;

/**
 * PlaceWise: Smart Student Placement, ATS Resume Screening & Eligibility Management System
 * Project Tagline: Your Skills. Your Eligibility. Your Career.
 * Chitkara University | Programming in Java Evaluation
 *
 * <p>Main application entry-point. Applies the saved FlatLaf theme, initialises
 * the database (or falls back to MockDataStore), then opens the main window.</p>
 */
public class PlaceWiseApp {

    private static final Logger LOGGER = Logger.getLogger(PlaceWiseApp.class.getName());

    public static void main(String[] args) {
        // 1. Apply saved theme (FlatLightLaf or FlatDarkLaf) via ThemeManager singleton.
        //    ThemeManager reads the user's last choice from java.util.prefs.Preferences.
        ThemeManager.initialize();

        // 2. Test database connectivity — falls back to MockDataStore if unavailable.
        boolean dbConnected = DatabaseConnection.getInstance().isAvailable();
        if (dbConnected) {
            LOGGER.info("Successfully connected to MySQL 8.x database: placewise_db");
        } else {
            LOGGER.info("MySQL 8.x currently offline. PlaceWise running in high-fidelity demonstration mode.");
        }

        // Register clean JVM shutdown hook to close pooled JDBC connections
        Runtime.getRuntime().addShutdownHook(new Thread(() -> DatabaseConnection.getInstance().shutdown()));

        // 3. Launch the UI on the Event Dispatch Thread (EDT) — mandatory for Swing thread safety.
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
