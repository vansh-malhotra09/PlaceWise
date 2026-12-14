package com.placewise.util;

import com.placewise.config.AppConfig;
import com.placewise.view.components.PlaceWiseLogo;
import com.placewise.view.components.SidebarButton;
import com.placewise.view.components.StatusBadge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;

/**
 * Central Swing UI utility providing theme-aware components, dialogs,
 * toasts, table styling, and consistent layout formatting.
 */
public final class UIUtil {

    private UIUtil() {
        // Utility class - prevent instantiation
    }

    // ─── Theme Colors Shortcut ───────────────────────────────────────────────────

    public static Color contentBg()    { return ThemeManager.getInstance().contentBg(); }
    public static Color cardBg()       { return ThemeManager.getInstance().cardBg(); }
    public static Color cardBorder()   { return ThemeManager.getInstance().cardBorder(); }
    public static Color textPrimary()  { return ThemeManager.getInstance().textPrimary(); }
    public static Color textSecondary(){ return ThemeManager.getInstance().textSecondary(); }
    public static Color tableStripe()  { return ThemeManager.getInstance().tableStripe(); }
    public static Color tableSelection(){ return ThemeManager.getInstance().tableSelection(); }

    // ─── Dialogs ─────────────────────────────────────────────────────────────────

    public static void showSuccess(Component parent, String message) {
        showSuccess(parent, message, "Success");
    }

    public static void showSuccess(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        showError(parent, message, "Error");
    }

    public static void showError(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean showConfirm(Component parent, String message) {
        return showConfirm(parent, message, "Confirm");
    }

    public static boolean showConfirm(Component parent, String message, String title) {
        int result = JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    public static void showWarning(Component parent, String message) {
        showWarning(parent, message, "Warning");
    }

    public static void showWarning(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    // ─── Toast Notifications ─────────────────────────────────────────────────────

    /**
     * Displays a non-intrusive floating toast notification near the bottom of the parent window.
     */
    public static void showToast(Component parent, String message, boolean isError) {
        runOnEDT(() -> {
            Window window = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
            if (window == null) {
                if (isError) showError(parent, message);
                else showSuccess(parent, message);
                return;
            }

            JWindow toast = new JWindow(window);
            toast.setBackground(new Color(0, 0, 0, 0));

            JPanel content = new JPanel(new BorderLayout(8, 0)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(isError ? new Color(220, 38, 38) : new Color(22, 163, 74));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.dispose();
                }
            };
            content.setOpaque(false);
            content.setBorder(new EmptyBorder(10, 20, 10, 20));

            JLabel label = new JLabel(message);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(Color.WHITE);
            content.add(label, BorderLayout.CENTER);

            toast.setContentPane(content);
            toast.pack();

            Point loc = window.getLocationOnScreen();
            int x = loc.x + (window.getWidth() - toast.getWidth()) / 2;
            int y = loc.y + window.getHeight() - toast.getHeight() - 40;
            toast.setLocation(x, y);
            toast.setVisible(true);

            Timer timer = new Timer(2800, e -> toast.dispose());
            timer.setRepeats(false);
            timer.start();
        });
    }

    // ─── About / Help Dialog ─────────────────────────────────────────────────────

    /**
     * Displays an About & Help dialog with evaluation details and demo credentials.
     */
    public static void showAboutDialog(Component parent) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));
        panel.setBackground(cardBg());

        JLabel title = new JLabel(AppConfig.APP_NAME + " v" + AppConfig.APP_VERSION);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(textPrimary());
        panel.add(title, BorderLayout.NORTH);

        JTextArea info = new JTextArea(
                "Smart Student Placement, ATS Resume Screening & Eligibility Management System\n" +
                "Chitkara University | Programming in Java Evaluation\n\n" +
                "System Credentials for Evaluation:\n" +
                "  • Student Demo:\n" +
                "      Email:    aman.sharma@chitkara.edu.in\n" +
                "      Password: student123\n\n" +
                "  • Admin Demo:\n" +
                "      Email:    admin@placewise.com\n" +
                "      Password: admin123\n\n" +
                "Key Features:\n" +
                "  • Role-based access control (RBAC) enforced in the service layer\n" +
                "  • Multi-pillar ATS resume analysis (skills, keywords, projects, education)\n" +
                "  • Academic verification (read-only for students, admin-governed)\n" +
                "  • Runtime FlatLaf theme switching with persistent preferences\n" +
                "  • 15-minute inactivity session security and BCrypt authentication"
        );
        info.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        info.setForeground(textPrimary());
        info.setBackground(cardBg());
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        panel.add(new JScrollPane(info), BorderLayout.CENTER);

        JOptionPane.showMessageDialog(parent, panel, "About " + AppConfig.APP_NAME, JOptionPane.PLAIN_MESSAGE);
    }

    // ─── Styled Components ───────────────────────────────────────────────────────

    public static JButton createStyledButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setFont(new Font(Constants.FONT_FAMILY, Font.BOLD, Constants.FONT_SIZE_NORMAL));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width, Constants.BUTTON_HEIGHT));
        return button;
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, ThemeManager.getInstance().accentBlue(), Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return createStyledButton(text, ThemeManager.getInstance().successGreen(), Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        JButton button = createStyledButton(text, ThemeManager.getInstance().isDark() ? new Color(50, 50, 70) : Constants.LIGHT_GRAY, textPrimary());
        button.setBorderPainted(true);
        return button;
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, ThemeManager.getInstance().dangerRed(), Color.WHITE);
    }

    /**
     * Creates a theme-aware top-right "Switch Account / Logout" button used in portal headers.
     */
    public static JButton createSwitchAccountButton(Runnable onLogout) {
        JButton btn = new JButton("Switch Account / Logout");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(ThemeManager.getInstance().dangerRed());
        btn.setBackground(ThemeManager.getInstance().cardBg());
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            if (onLogout != null) onLogout.run();
        });
        return btn;
    }

    /**
     * Builds a shared sidebar brand header panel with the vector PlaceWise emblem.
     */
    public static JPanel createSidebarBrandPanel(String portalTitle) {
        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(18, 16, 16, 16));
        brandPanel.add(PlaceWiseLogo.createBrandHeader(32, portalTitle, true), BorderLayout.CENTER);
        return brandPanel;
    }

    /**
     * Builds the shared 11th sidebar navigation button for instant Logout / Account Switch.
     */
    public static SidebarButton createSidebarLogoutNavButton(Runnable onLogout) {
        SidebarButton btn = new SidebarButton("11. Logout / Switch");
        btn.setMaximumSize(new Dimension(220, 38));
        btn.setForeground(ThemeManager.getInstance().sidebarDanger());
        btn.addActionListener(e -> {
            if (onLogout != null) onLogout.run();
        });
        return btn;
    }

    /**
     * Builds the shared side-by-side bottom sidebar footer action row (Theme toggle + Logout).
     */
    public static JPanel createSidebarActionRow(Runnable onLogout) {
        JPanel actionRow = new JPanel(new GridLayout(1, 2, 6, 0));
        actionRow.setOpaque(false);
        actionRow.setMaximumSize(new Dimension(210, 32));

        JButton themeBtn = ThemeManager.getInstance().buildToggleButton();
        themeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        actionRow.add(themeBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        logoutBtn.setForeground(ThemeManager.getInstance().dangerRed());
        logoutBtn.setBackground(ThemeManager.getInstance().sidebarButtonBg());
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            if (onLogout != null) onLogout.run();
        });
        actionRow.add(logoutBtn);
        return actionRow;
    }

    public static JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font(Constants.FONT_FAMILY, Font.PLAIN, Constants.FONT_SIZE_NORMAL));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder(), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, Constants.FIELD_HEIGHT));
        return field;
    }

    public static JTextField createStyledTextField(String text) {
        JTextField field = createStyledTextField();
        field.setText(text);
        return field;
    }

    public static JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font(Constants.FONT_FAMILY, Font.PLAIN, Constants.FONT_SIZE_NORMAL));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder(), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, Constants.FIELD_HEIGHT));
        return field;
    }

    public static JLabel createStyledLabel(String text, int fontSize, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Constants.FONT_FAMILY, Font.PLAIN, fontSize));
        label.setForeground(color);
        return label;
    }

    public static JLabel createStyledLabel(String text, int fontSize) {
        return createStyledLabel(text, fontSize, textPrimary());
    }

    public static JLabel createBoldLabel(String text, int fontSize, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Constants.FONT_FAMILY, Font.BOLD, fontSize));
        label.setForeground(color);
        return label;
    }

    public static JLabel createBoldLabel(String text, int fontSize) {
        return createBoldLabel(text, fontSize, textPrimary());
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cardBg());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(cardBorder());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(Constants.PADDING_LARGE, Constants.PADDING_LARGE,
                Constants.PADDING_LARGE, Constants.PADDING_LARGE));
        return panel;
    }

    // ─── Table Styling ───────────────────────────────────────────────────────────

    /**
     * Applies professional styling to a JTable:
     * <ul>
     *   <li>36px row height</li>
     *   <li>Alternating row stripe colors from active theme</li>
     *   <li>Theme-aware selection colors</li>
     *   <li>Status badge renderer for status/result columns (SELECTED, REJECTED, SHORTLISTED, APPLIED)</li>
     *   <li>Proper alignment: text left, numbers right, status centered</li>
     *   <li>Truncation tooltips on cell hover</li>
     * </ul>
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(cardBorder());
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setReorderingAllowed(false);

        // Apply custom cell renderers across all columns
        TableCellRenderer baseRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                String valStr = value != null ? value.toString() : "";
                setToolTipText(valStr);

                // Alternating stripe
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? cardBg() : tableStripe());
                    c.setForeground(textPrimary());
                } else {
                    c.setBackground(tableSelection());
                    c.setForeground(textPrimary());
                }

                // Alignment
                String colName = t.getColumnName(col).toLowerCase();
                if (colName.contains("id") || colName.contains("year") || colName.contains("cgpa")
                        || colName.contains("score") || colName.contains("package") || colName.contains("ctc")
                        || colName.contains("backlogs")) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (colName.contains("status") || colName.contains("result") || colName.contains("eligible")) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                return c;
            }
        };

        // Status Badge Table Cell Renderer
        TableCellRenderer statusBadgeRenderer = new TableCellRenderer() {
            private final StatusBadge badge = new StatusBadge("");

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JPanel container = new JPanel(new GridBagLayout());
                container.setOpaque(true);
                if (!isSelected) {
                    container.setBackground(row % 2 == 0 ? cardBg() : tableStripe());
                } else {
                    container.setBackground(tableSelection());
                }

                String text = value != null ? value.toString() : "";
                badge.setStatus(text);
                container.add(badge);
                container.setToolTipText(text);
                return container;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            String colName = table.getColumnName(i).toLowerCase();
            TableColumn col = table.getColumnModel().getColumn(i);
            if (colName.contains("status") || colName.contains("result")) {
                col.setCellRenderer(statusBadgeRenderer);
                col.setPreferredWidth(140);
                col.setMinWidth(120);
            } else {
                col.setCellRenderer(baseRenderer);
                if (colName.contains("id")) {
                    col.setPreferredWidth(60);
                    col.setMaxWidth(80);
                } else if (colName.contains("package") || colName.contains("ctc")) {
                    col.setPreferredWidth(100);
                } else if (colName.contains("date")) {
                    col.setPreferredWidth(110);
                }
            }
        }
    }

    public static void runOnEDT(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }
}