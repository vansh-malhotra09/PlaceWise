package com.placewise.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Application configuration loader that reads properties from
 * application.properties on the classpath.
 */
public class AppConfig {
    private static final Properties properties = new Properties();
    private static boolean loaded = false;

    static {
        loadProperties();
    }

    private AppConfig() {
        // Utility class — prevent instantiation
    }

    private static void loadProperties() {
        try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (is != null) {
                properties.load(is);
                loaded = true;
            }
        } catch (IOException e) {
            System.err.println("Failed to load application.properties: " + e.getMessage());
        }
    }

    /**
     * Gets a property value by key, returning empty string if not found.
     *
     * @param key the property key
     * @return the property value or empty string
     */
    public static String get(String key) {
        return properties.getProperty(key, "");
    }

    /**
     * Gets a property value by key with a default fallback.
     *
     * @param key          the property key
     * @param defaultValue the default value if key is not found
     * @return the property value or defaultValue
     */
    public static String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Gets an integer property value with a default fallback.
     *
     * @param key          the property key
     * @param defaultValue the default value if key is not found or not parseable
     * @return the parsed integer value or defaultValue
     */
    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Gets a double property value with a default fallback.
     *
     * @param key          the property key
     * @param defaultValue the default value if key is not found or not parseable
     * @return the parsed double value or defaultValue
     */
    public static double getDouble(String key, double defaultValue) {
        try {
            return Double.parseDouble(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Returns whether the properties file was successfully loaded.
     *
     * @return true if loaded
     */
    public static boolean isLoaded() {
        return loaded;
    }

    // ─── Application Constants ───────────────────────────────────────────────────
    public static final String APP_NAME    = "PlaceWise";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_TAGLINE = "Your Skills. Your Eligibility. Your Career.";

    /**
     * When true, the Login screen shows "Student Demo" / "Admin Demo" quick-fill buttons.
     * Set to false before deploying to production so credentials are never pre-filled.
     */
    public static final boolean DEMO_MODE = true;

    /** Current graduation year used as the default in forms and seed data. */
    public static final int CURRENT_GRAD_YEAR = 2026;
}
