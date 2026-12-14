package com.placewise.view.components;

import com.placewise.util.ThemeManager;

import javax.swing.*;
import java.awt.*;

/**
 * Modern dashboard metric card widget. Fully theme-aware with support
 * for runtime light and dark palette switching.
 */
public class MetricCard extends JPanel {

    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtextLabel;

    public MetricCard(String title, String value, String subtext, Color accentColor) {
        setLayout(new BorderLayout(10, 8));
        refreshTheme();

        // Top Accent indicator + Title
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topPanel.setOpaque(false);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentColor);
                g2.fillOval(0, 2, 8, 8);
            }
        };
        dot.setPreferredSize(new Dimension(10, 12));
        dot.setOpaque(false);
        topPanel.add(dot);

        titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLabel.setForeground(ThemeManager.getInstance().textSecondary());
        topPanel.add(titleLabel);

        add(topPanel, BorderLayout.NORTH);

        // Value in center
        valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(ThemeManager.getInstance().textPrimary());
        add(valueLabel, BorderLayout.CENTER);

        // Subtext at bottom
        subtextLabel = new JLabel(subtext);
        subtextLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtextLabel.setForeground(ThemeManager.getInstance().textSecondary());
        add(subtextLabel, BorderLayout.SOUTH);
    }

    public void setValue(String val) {
        valueLabel.setText(val);
    }

    public void setSubtext(String sub) {
        subtextLabel.setText(sub);
    }

    public void refreshTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        setBackground(tm.cardBg());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tm.cardBorder(), 1, true),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        if (titleLabel != null) titleLabel.setForeground(tm.textSecondary());
        if (valueLabel != null) valueLabel.setForeground(tm.textPrimary());
        if (subtextLabel != null) subtextLabel.setForeground(tm.textSecondary());
    }

    @Override
    public void updateUI() {
        super.updateUI();
        refreshTheme();
    }
}
