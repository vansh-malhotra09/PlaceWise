package com.placewise.util;

import java.awt.*;

/**
 * Application-wide constants including color palette, fonts, and dimensions.
 */
public final class Constants {

    private Constants() {
        // Utility class - prevent instantiation
    }

    // ─── Color Palette ───────────────────────────────────────────────────
    public static final Color NAVY_BLUE = new Color(15, 23, 42);
    public static final Color WHITE = Color.WHITE;
    public static final Color LIGHT_GRAY = new Color(241, 245, 249);
    public static final Color ACCENT_PURPLE = new Color(99, 102, 241);
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);
    public static final Color SUCCESS_GREEN = new Color(34, 197, 94);
    public static final Color ERROR_RED = new Color(239, 68, 68);
    public static final Color WARNING_ORANGE = new Color(249, 115, 22);
    public static final Color CARD_BG = new Color(255, 255, 255);
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    public static final Color BORDER_COLOR = new Color(226, 232, 240);

    // ─── Font Sizes ──────────────────────────────────────────────────────
    public static final int FONT_SIZE_SMALL = 11;
    public static final int FONT_SIZE_NORMAL = 13;
    public static final int FONT_SIZE_MEDIUM = 15;
    public static final int FONT_SIZE_LARGE = 18;
    public static final int FONT_SIZE_XLARGE = 22;
    public static final int FONT_SIZE_TITLE = 28;
    public static final int FONT_SIZE_HEADER = 36;

    // ─── Font Names ──────────────────────────────────────────────────────
    public static final String FONT_FAMILY = "Segoe UI";
    public static final String FONT_FAMILY_MONO = "JetBrains Mono";

    // ─── Padding & Spacing ───────────────────────────────────────────────
    public static final int PADDING_XSMALL = 4;
    public static final int PADDING_SMALL = 8;
    public static final int PADDING_MEDIUM = 12;
    public static final int PADDING_NORMAL = 16;
    public static final int PADDING_LARGE = 24;
    public static final int PADDING_XLARGE = 32;

    // ─── Dimensions ──────────────────────────────────────────────────────
    public static final int SIDEBAR_WIDTH = 250;
    public static final int BUTTON_HEIGHT = 40;
    public static final int FIELD_HEIGHT = 38;
    public static final int CARD_BORDER_RADIUS = 12;
    public static final int BUTTON_BORDER_RADIUS = 8;
    public static final Dimension WINDOW_SIZE = new Dimension(1280, 800);
    public static final Dimension DIALOG_SIZE = new Dimension(500, 400);
    public static final Dimension LOGIN_SIZE = new Dimension(900, 600);

    // ─── File Constraints ────────────────────────────────────────────────
    public static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB
    public static final String[] ALLOWED_RESUME_EXTENSIONS = {".pdf", ".docx"};

    // ─── Database ────────────────────────────────────────────────────────
    public static final String DB_NAME = "placewise_db";
}
