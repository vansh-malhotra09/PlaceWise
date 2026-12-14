package com.placewise.view.components;

import com.placewise.util.ThemeManager;

import javax.swing.*;
import java.awt.*;

/**
 * Beautiful circular score gauge component for the ATS result screen.
 * Displays large central number, circular progress track, and status indicator.
 */
public class CircularScoreIndicator extends JComponent {

    private int score = 0;
    private int maxScore = 100;
    private int borderline = 70;

    public CircularScoreIndicator(int score, int borderline) {
        this.score = score;
        this.borderline = borderline;
        setPreferredSize(new Dimension(170, 170));
    }

    public void setScore(int score) {
        this.score = score;
        repaint();
    }

    public void setBorderline(int borderline) {
        this.borderline = borderline;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 20;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        int strokeWidth = 14;

        // Background Track
        ThemeManager tm = ThemeManager.getInstance();
        g2.setColor(tm.isDark() ? new Color(50, 50, 70) : new Color(241, 245, 249));
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(x + strokeWidth / 2, y + strokeWidth / 2, size - strokeWidth, size - strokeWidth, 0, 360);

        // Progress Arc
        Color arcColor;
        if (score >= borderline) {
            arcColor = new Color(34, 197, 94); // Green: Eligible
        } else if (score >= borderline - 10) {
            arcColor = new Color(249, 115, 22); // Orange: Borderline Warning
        } else {
            arcColor = new Color(239, 68, 68); // Red: Not Eligible
        }

        g2.setColor(arcColor);
        int angle = (int) Math.round(((double) score / maxScore) * 360.0);
        g2.drawArc(x + strokeWidth / 2, y + strokeWidth / 2, size - strokeWidth, size - strokeWidth, 90, -angle);

        // Central Score Text
        g2.setColor(tm.textPrimary());
        g2.setFont(new Font("Segoe UI", Font.BOLD, 38));
        String text = String.valueOf(score);
        FontMetrics fm = g2.getFontMetrics();
        int textX = x + (size - fm.stringWidth(text)) / 2;
        int textY = y + (size / 2) + (fm.getAscent() / 3);
        g2.drawString(text, textX, textY);

        // Subtext "/ 100"
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(tm.textSecondary());
        String sub = "/ 100";
        FontMetrics subFm = g2.getFontMetrics();
        g2.drawString(sub, x + (size - subFm.stringWidth(sub)) / 2, textY + 18);

        g2.dispose();
    }
}
