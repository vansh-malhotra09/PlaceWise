package com.placewise.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/**
 * Custom vector logo generator for PlaceWise.
 *
 * <p>Renders a modern, high-DPI academic and career placement emblem:
 * a vibrant rounded gradient shield featuring a stylized graduation cap
 * merged with an upward career trajectory arrow.</p>
 */
public final class PlaceWiseLogo {

    private PlaceWiseLogo() {
        // Utility / factory class
    }

    /**
     * Creates a high-resolution BufferedImage of the PlaceWise emblem.
     *
     * @param width  desired width in pixels
     * @param height desired height in pixels
     * @return rendered BufferedImage
     */
    public static BufferedImage createImage(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        // Enable maximum rendering quality and anti-aliasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int pad = (int) Math.max(1, width * 0.04);
        int w = width - 2 * pad;
        int h = height - 2 * pad;
        int arc = (int) (w * 0.30);

        // ── 1. Gradient Rounded Background ───────────────────────────────────────
        RoundRectangle2D bg = new RoundRectangle2D.Double(pad, pad, w, h, arc, arc);

        // Electric Blue (#2563EB) to Indigo (#4F46E5) to Violet (#7C3AED)
        GradientPaint gp = new GradientPaint(
                pad, pad, new Color(37, 99, 235),
                pad + w, pad + h, new Color(124, 58, 237)
        );
        g2.setPaint(gp);
        g2.fill(bg);

        // Subtle specular highlight on upper half
        GradientPaint highlight = new GradientPaint(
                pad, pad, new Color(255, 255, 255, 70),
                pad, pad + h / 2f, new Color(255, 255, 255, 0)
        );
        g2.setPaint(highlight);
        g2.fill(new RoundRectangle2D.Double(pad, pad, w, h * 0.55, arc, arc));

        // 1.5px Outer Border
        g2.setStroke(new BasicStroke((float) Math.max(1.0, width * 0.035)));
        g2.setColor(new Color(255, 255, 255, 120));
        g2.draw(bg);

        // ── 2. Vector Emblems (Graduation Cap + Career Arrow) ─────────────────────
        g2.setColor(Color.WHITE);

        double cx = pad + w * 0.50;
        double cy = pad + h * 0.50;

        // A. Graduation Cap (Mortarboard diamond)
        Path2D.Double mortar = new Path2D.Double();
        mortar.moveTo(cx, pad + h * 0.22);              // Top point
        mortar.lineTo(pad + w * 0.82, pad + h * 0.38);  // Right point
        mortar.lineTo(cx, pad + h * 0.50);              // Bottom point
        mortar.lineTo(pad + w * 0.18, pad + h * 0.38);  // Left point
        mortar.closePath();
        g2.fill(mortar);

        // Cap Under-skull cap
        Path2D.Double skull = new Path2D.Double();
        skull.moveTo(pad + w * 0.32, pad + h * 0.44);
        skull.quadTo(cx, pad + h * 0.58, pad + w * 0.68, pad + h * 0.44);
        skull.lineTo(pad + w * 0.64, pad + h * 0.54);
        skull.quadTo(cx, pad + h * 0.66, pad + w * 0.36, pad + h * 0.54);
        skull.closePath();
        g2.setColor(new Color(241, 245, 249, 230));
        g2.fill(skull);

        // Cap Tassel
        g2.setColor(new Color(253, 224, 71)); // Gold tassel
        g2.setStroke(new BasicStroke((float) Math.max(1.2, width * 0.03), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double tassel = new Path2D.Double();
        tassel.moveTo(cx, pad + h * 0.36);
        tassel.lineTo(pad + w * 0.22, pad + h * 0.45);
        tassel.lineTo(pad + w * 0.20, pad + h * 0.56);
        g2.draw(tassel);

        // Tassel bead
        g2.fill(new Ellipse2D.Double(pad + w * 0.17, pad + h * 0.56, Math.max(2.5, width * 0.06), Math.max(2.5, width * 0.06)));

        // B. Upward Career Trajectory Arrow (Ascending Growth Chevron)
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke((float) Math.max(2.0, width * 0.075), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Chevron pointing upwards
        Path2D.Double arrow = new Path2D.Double();
        arrow.moveTo(pad + w * 0.30, pad + h * 0.76);
        arrow.lineTo(cx, pad + h * 0.62);
        arrow.lineTo(pad + w * 0.70, pad + h * 0.76);
        g2.draw(arrow);

        // Arrow central vertical stem
        g2.draw(new Line2D.Double(cx, pad + h * 0.63, cx, pad + h * 0.84));

        g2.dispose();
        return img;
    }

    /**
     * Creates an ImageIcon of the emblem.
     */
    public static ImageIcon createIcon(int size) {
        return new ImageIcon(createImage(size, size));
    }

    /**
     * Creates a JLabel containing the emblem icon.
     */
    public static JLabel createBadge(int size) {
        JLabel lbl = new JLabel(createIcon(size));
        lbl.setPreferredSize(new Dimension(size, size));
        return lbl;
    }

    /**
     * Creates a complete branded brand header component (Icon + "PlaceWise" + Tagline).
     *
     * @param iconSize  badge size (e.g. 36 or 48)
     * @param subtitle  optional subtitle (e.g. "Student Portal" or "University Placement")
     * @param isDarkBg  whether rendered over a dark background (like sidebar)
     * @return JPanel containing the brand elements
     */
    public static JPanel createBrandHeader(int iconSize, String subtitle, boolean isDarkBg) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setOpaque(false);

        JLabel iconLabel = createBadge(iconSize);
        panel.add(iconLabel);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        // "Place" (White/Dark) + "Wise" (Electric Blue)
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setOpaque(false);

        JLabel placeLbl = new JLabel("Place");
        placeLbl.setFont(new Font("Segoe UI", Font.BOLD, iconSize <= 36 ? 20 : 26));
        placeLbl.setForeground(isDarkBg ? Color.WHITE : new Color(15, 23, 42));

        JLabel wiseLbl = new JLabel("Wise");
        wiseLbl.setFont(new Font("Segoe UI", Font.BOLD, iconSize <= 36 ? 20 : 26));
        wiseLbl.setForeground(new Color(59, 130, 246)); // Electric blue

        titleRow.add(placeLbl);
        titleRow.add(wiseLbl);
        textPanel.add(titleRow);

        if (subtitle != null && !subtitle.isBlank()) {
            JLabel subLbl = new JLabel(subtitle);
            subLbl.setFont(new Font("Segoe UI", Font.PLAIN, iconSize <= 36 ? 11 : 12));
            subLbl.setForeground(isDarkBg ? new Color(148, 163, 184) : new Color(100, 116, 139));
            textPanel.add(subLbl);
        }

        panel.add(textPanel);
        return panel;
    }
}
