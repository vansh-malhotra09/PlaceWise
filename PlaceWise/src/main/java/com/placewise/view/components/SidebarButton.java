package com.placewise.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern flat sidebar navigation button with active state highlighting (left accent bar),
 * theme-consistent backgrounds, and smooth hover transitions.
 */
public class SidebarButton extends JButton {

    private boolean active = false;
    private boolean hovered = false;

    private static final Color DEFAULT_BG = new Color(15, 23, 42); // Navy
    private static final Color HOVER_BG   = new Color(30, 41, 59);   // Slate 800
    private static final Color ACTIVE_BG  = new Color(30, 41, 59);   // Deep Slate Active
    private static final Color ACCENT_BAR = new Color(59, 130, 246); // Electric Blue Bar
    private static final Color TEXT_INACTIVE = new Color(148, 163, 184); // Slate 400
    private static final Color TEXT_ACTIVE   = Color.WHITE;

    public SidebarButton(String text) {
        super(text);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setForeground(TEXT_INACTIVE);
        setBackground(DEFAULT_BG);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setHorizontalAlignment(SwingConstants.LEFT);
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                if (!active) {
                    setForeground(Color.WHITE);
                }
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                if (!active) {
                    setForeground(TEXT_INACTIVE);
                }
                repaint();
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        setForeground(active ? TEXT_ACTIVE : TEXT_INACTIVE);
        repaint();
    }

    public boolean isActive() {
        return active;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Background
        if (active) {
            g2.setColor(ACTIVE_BG);
            g2.fillRoundRect(0, 0, w, h, 6, 6);

            // Left vertical accent bar indicating active section
            g2.setColor(ACCENT_BAR);
            g2.fillRect(0, 4, 4, h - 8);
        } else if (hovered) {
            g2.setColor(HOVER_BG);
            g2.fillRoundRect(0, 0, w, h, 6, 6);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
