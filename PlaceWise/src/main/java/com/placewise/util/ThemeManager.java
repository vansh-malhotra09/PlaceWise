package com.placewise.util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.Preferences;

/**
 * Singleton manager for runtime light/dark theme switching using FlatLaf.
 *
 * <p>The user's choice is persisted between runs with {@link java.util.prefs.Preferences}
 * so the application reopens in the same theme that was last selected.</p>
 *
 * <p>Usage in a button: {@code ThemeManager.getInstance().toggleTheme();}</p>
 */
public class ThemeManager {

    private static final Logger LOGGER = Logger.getLogger(ThemeManager.class.getName());

    // Preferences key used to persist the chosen theme
    private static final String PREF_KEY_DARK = "placewise.dark.theme";

    // Singleton instance
    private static ThemeManager instance;

    // Current state
    private boolean darkMode;

    // Java Preferences node — stored per user, per application
    private final Preferences prefs = Preferences.userRoot().node("com/placewise");

    // Thread-safe listener list for custom components needing runtime theme refresh
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    // ─── Singleton ─────────────────────────────────────────────────────────────

    private ThemeManager() {
        // Load last saved preference; default is light mode
        darkMode = prefs.getBoolean(PREF_KEY_DARK, false);
    }

    /** Returns the single ThemeManager instance (thread-safe). */
    public static synchronized ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    // ─── Initialization ────────────────────────────────────────────────────────

    /**
     * Must be called at application startup (before the first JFrame is shown)
     * to apply the saved theme preference.
     */
    public static void initialize() {
        boolean dark = getInstance().isDark();
        try {
            if (dark) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            applyCustomProperties();
        } catch (Exception e) {
            // Fall back to default look and feel if FlatLaf fails
            LOGGER.log(Level.WARNING, "Could not initialize FlatLaf theme", e);
        }
    }

    // ─── Theme Switching ───────────────────────────────────────────────────────

    /** Registers a listener invoked after every runtime theme switch. */
    public void addThemeChangeListener(Runnable listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /** Removes a previously registered theme change listener. */
    public void removeThemeChangeListener(Runnable listener) {
        listeners.remove(listener);
    }

    /**
     * Toggles between light and dark mode at runtime.
     * Also persists the new choice to Preferences.
     */
    public void toggleTheme() {
        setDark(!darkMode);
    }

    /**
     * Switches to the requested mode using {@code FlatLaf.setup()} and
     * {@code FlatLaf.updateUI()}, and notifies registered listeners.
     *
     * @param dark {@code true} for dark mode, {@code false} for light mode
     */
    public void setDark(boolean dark) {
        this.darkMode = dark;
        prefs.putBoolean(PREF_KEY_DARK, dark);

        try {
            if (dark) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            applyCustomProperties();

            // Refresh every open window and notify listeners
            FlatLaf.updateUI();
            for (Window w : Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(w);
            }
            for (Runnable listener : listeners) {
                listener.run();
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to switch FlatLaf theme dynamically", e);
        }
    }

    // ─── Colour Palette ────────────────────────────────────────────────────────

    /**
     * Returns the sidebar background colour — always dark navy regardless of mode.
     * The sidebar stays dark in both light and dark themes per the design spec.
     */
    public Color sidebarBg() {
        return new Color(15, 23, 42);
    }

    /** Returns the sidebar hover colour. */
    public Color sidebarHover() {
        return new Color(30, 41, 59);
    }

    /** Returns the sidebar active-item accent bar colour. */
    public Color sidebarAccent() {
        return new Color(59, 130, 246);
    }

    /** Returns the main content area background. */
    public Color contentBg() {
        return darkMode ? new Color(30, 30, 46) : new Color(248, 250, 252);
    }

    /** Returns the card / panel background. */
    public Color cardBg() {
        return darkMode ? new Color(42, 42, 60) : Color.WHITE;
    }

    /** Returns the card border colour. */
    public Color cardBorder() {
        return darkMode ? new Color(60, 60, 80) : new Color(226, 232, 240);
    }

    /** Returns the primary text colour for body / labels. */
    public Color textPrimary() {
        return darkMode ? new Color(220, 220, 240) : new Color(15, 23, 42);
    }

    /** Returns the secondary / muted text colour. */
    public Color textSecondary() {
        return darkMode ? new Color(140, 150, 170) : new Color(100, 116, 139);
    }

    /** Returns the chart background. */
    public Color chartBg() {
        return darkMode ? new Color(42, 42, 60) : Color.WHITE;
    }

    /** Returns the chart grid-line colour. */
    public Color chartGrid() {
        return darkMode ? new Color(60, 60, 80) : new Color(226, 232, 240);
    }

    /** Returns the chart axis / tick label colour. */
    public Color chartText() {
        return darkMode ? new Color(190, 200, 220) : new Color(50, 50, 80);
    }

    /** Returns the table row-stripe (even rows) background. */
    public Color tableStripe() {
        return darkMode ? new Color(38, 38, 55) : new Color(249, 250, 251);
    }

    /** Returns the table selection background. */
    public Color tableSelection() {
        return darkMode ? new Color(55, 80, 130) : new Color(219, 234, 254);
    }

    /** Returns primary action accent blue. */
    public Color accentBlue() {
        return new Color(59, 130, 246);
    }

    /** Returns stronger button blue for sign-in / highlights. */
    public Color accentPrimaryDark() {
        return new Color(37, 99, 235);
    }

    /** Returns success action green. */
    public Color successGreen() {
        return new Color(34, 197, 94);
    }

    /** Returns accessible success text foreground for active theme. */
    public Color successText() {
        return darkMode ? new Color(74, 222, 128) : new Color(22, 101, 52);
    }

    /** Returns danger / logout red. */
    public Color dangerRed() {
        return new Color(239, 68, 68);
    }

    /** Returns accessible danger text foreground for active theme. */
    public Color dangerText() {
        return darkMode ? new Color(248, 113, 113) : new Color(185, 28, 28);
    }

    /** Returns warning amber color. */
    public Color warningAmber() {
        return new Color(245, 158, 11);
    }

    /** Returns muted warning orange color. */
    public Color warningOrange() {
        return new Color(249, 115, 22);
    }

    /** Returns sidebar muted metadata text color. */
    public Color sidebarTextMuted() {
        return new Color(148, 163, 184);
    }

    /** Returns sidebar button background color. */
    public Color sidebarButtonBg() {
        return new Color(30, 41, 59);
    }

    /** Returns sidebar logout link red color. */
    public Color sidebarDanger() {
        return new Color(248, 113, 113);
    }

    /** Returns a theme-aware soft tinted background for badges/pills. */
    public Color badgeTint(Color baseColor) {
        return new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), darkMode ? 55 : 25);
    }

    // ─── Accessors ─────────────────────────────────────────────────────────────

    /** Returns {@code true} if dark mode is currently active. */
    public boolean isDark() {
        return darkMode;
    }

    /** Returns {@code true} if dark mode is currently active (alias for isDark). */
    public boolean isDarkMode() {
        return darkMode;
    }

    /** Returns a label for the toggle button: "Light Mode" if currently dark, "Dark Mode" if currently light. */
    public String toggleLabel() {
        return darkMode ? "Light Mode" : "Dark Mode";
    }

    // ─── Private Helpers ───────────────────────────────────────────────────────

    /**
     * Applies custom FlatLaf UI properties after each theme switch.
     * These tweak borders, fonts, and table grid lines to match PlaceWise style.
     */
    private static void applyCustomProperties() {
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("TextComponent.arc", 8);

        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("ScrollBar.width", 10);

        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);

        // Eliminate stray window decoration tooltips that get stuck on some monitors/Swing versions
        UIManager.put("TitlePane.closeButton.toolTipText", null);
        UIManager.put("TitlePane.iconifyButton.toolTipText", null);
        UIManager.put("TitlePane.maximizeButton.toolTipText", null);
        UIManager.put("TitlePane.restoreButton.toolTipText", null);

        // Consistent font across the app
        Font segoe = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("Label.font", segoe);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("TextField.font", segoe);
        UIManager.put("ComboBox.font", segoe);
        UIManager.put("Table.font", segoe);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));
    }

    /**
     * Builds a small theme-toggle JButton suitable for embedding in any toolbar or sidebar.
     * Clicking the button switches the theme for the whole application.
     *
     * @return a fully configured JButton
     */
    public JButton buildToggleButton() {
        JButton btn = new JButton(toggleLabel());
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Switch between light and dark theme");
        btn.addActionListener(e -> toggleTheme());
        addThemeChangeListener(() -> btn.setText(toggleLabel()));
        return btn;
    }
}
