package com.placewise.view.components;

import javax.swing.*;
import java.awt.*;

/**
 * Clean status pill badge for displaying eligibility states and application stages.
 */
public class StatusBadge extends JLabel {

    private Color bgColor;
    private Color textColor;

    public StatusBadge(String text) {
        super(text);
        setFont(new Font("Segoe UI", Font.BOLD, 11));
        setHorizontalAlignment(SwingConstants.CENTER);
        setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        updateColors(text);
    }

    public void setStatus(String status) {
        setText(status);
        updateColors(status);
        repaint();
    }

    private void updateColors(String status) {
        if (status == null) status = "";
        String s = status.toUpperCase().trim();

        if (s.contains("SELECTED") || (s.contains("ELIGIBLE") && !s.contains("NOT")) || s.equals("PASSED")) {
            bgColor = new Color(220, 252, 231); // Light Green
            textColor = new Color(22, 101, 52); // Dark Green
        } else if (s.contains("REJECTED") || s.contains("NOT ELIGIBLE") || s.contains("CANCELLED") || s.equals("FAILED")) {
            bgColor = new Color(254, 226, 226); // Light Red
            textColor = new Color(185, 28, 28); // Dark Red
        } else if (s.contains("SHORTLISTED") || s.contains("INTERVIEW") || s.contains("REVIEW") || s.contains("PENDING")) {
            bgColor = new Color(254, 243, 199); // Amber
            textColor = new Color(180, 83, 9);  // Dark Amber
        } else if (s.contains("APPLIED") || s.contains("ACTIVE")) {
            bgColor = new Color(219, 234, 254); // Blue
            textColor = new Color(29, 78, 216); // Dark Blue
        } else {
            bgColor = new Color(241, 245, 249); // Neutral Slate
            textColor = new Color(71, 85, 105);
        }
        setForeground(textColor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bgColor != null ? bgColor : new Color(241, 245, 249));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();

        super.paintComponent(g);
    }
}
