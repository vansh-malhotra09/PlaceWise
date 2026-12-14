package com.placewise.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Validates and reports the status of the MySQL database tables, views, and schemas.
 */
public class DatabaseInitializer {

    private static final Logger LOGGER = Logger.getLogger(DatabaseInitializer.class.getName());

    public static final String[] REQUIRED_TABLES = {
            "users", "students", "companies", "placement_drives",
            "skills", "student_skills", "drive_skills", "drive_keywords",
            "resumes", "ats_results", "ats_keywords", "ats_score_breakdown",
            "resume_suggestions", "applications", "notifications", "admin_settings"
    };

    /**
     * Checks which required tables exist in the database.
     */
    public static List<String> verifyDatabaseTables() {
        List<String> missingTables = new ArrayList<>();
        DatabaseConnection db = DatabaseConnection.getInstance();
        if (!db.isAvailable()) {
            LOGGER.warning("Database unavailable. Cannot verify tables.");
            return List.of(REQUIRED_TABLES);
        }

        Connection conn = null;
        try {
            conn = db.getConnection();
            DatabaseMetaData meta = conn.getMetaData();
            for (String table : REQUIRED_TABLES) {
                try (ResultSet rs = meta.getTables(null, null, table, new String[]{"TABLE"})) {
                    if (!rs.next()) {
                        missingTables.add(table);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.warning("Error checking database metadata: " + e.getMessage());
        } finally {
            if (conn != null) {
                db.releaseConnection(conn);
            }
        }
        return missingTables;
    }

    /**
     * Returns true if database is connected and all required tables exist.
     */
    public static boolean isDatabaseReady() {
        return DatabaseConnection.getInstance().isAvailable() && verifyDatabaseTables().isEmpty();
    }
}
