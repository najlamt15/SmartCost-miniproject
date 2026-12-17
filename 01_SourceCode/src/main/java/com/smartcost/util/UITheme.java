package com.smartcost.util;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class UITheme {

    public static final Color BG_MAIN = new Color(244, 247, 250);
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);
    public static final Color SIDEBAR_ACTIVE = new Color(19, 78, 120);
    public static final Color SIDEBAR_HOVER = new Color(26, 54, 84);
    public static final Color PRIMARY = new Color(19, 78, 120);
    public static final Color SUCCESS = new Color(20, 143, 154);
    public static final Color ACCENT_GOLD = new Color(217, 155, 38);
    public static final Color DANGER = new Color(180, 45, 45);
    public static final Color BORDER_SOFT = new Color(220, 228, 236);

    public enum ActionIconType {
        ADD,
        UPDATE,
        DELETE,
        RESET,
        SEARCH,
        EXPORT,
        IMPORT,
        LOGOUT
    }

    public static void styleButton(JButton btn, Color bg) {
        styleButton(btn, bg, null);
    }

    public static void styleButton(JButton btn, Color bg, Icon icon) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        if (icon != null) {
            btn.setIcon(icon);
            btn.setIconTextGap(6);
        }
    }

    public static Icon createActionIcon(ActionIconType type) {
        return new Icon() {
            private final int size = 14;

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (type) {
                    case ADD -> {
                        int cx = x + size / 2;
                        int cy = y + size / 2;
                        g2.drawLine(cx, y + 3, cx, y + size - 3);
                        g2.drawLine(x + 3, cy, x + size - 3, cy);
                    }
                    case UPDATE -> {
                        g2.drawArc(x + 2, y + 2, size - 4, size - 4, 35, 270);
                        g2.drawLine(x + size - 3, y + 2, x + size - 3, y + 6);
                        g2.drawLine(x + size - 3, y + 6, x + size - 7, y + 6);
                    }
                    case DELETE -> {
                        // Tutup & pegangan tong sampah
                        g2.drawLine(x + 2, y + 3, x + size - 2, y + 3);
                        g2.drawLine(x + 5, y + 1, x + size - 5, y + 1);
                        // Badan tong sampah
                        g2.drawRect(x + 3, y + 5, size - 6, size - 6);
                        g2.drawLine(x + 6, y + 7, x + 6, y + size - 3);
                        g2.drawLine(x + 8, y + 7, x + 8, y + size - 3);
                    }
                    case RESET -> {
                        g2.drawLine(x + 3, y + 3, x + size - 3, y + size - 3);
                        g2.drawLine(x + size - 3, y + 3, x + 3, y + size - 3);
                    }
                    case SEARCH -> {
                        g2.drawOval(x + 2, y + 2, 7, 7);
                        g2.drawLine(x + 8, y + 8, x + size - 2, y + size - 2);
                    }
                    case EXPORT -> {
                        g2.drawRect(x + 2, y + 2, size - 4, size - 4);
                        g2.drawLine(x + 7, y + 9, x + 7, y + 4);
                        g2.drawLine(x + 5, y + 6, x + 7, y + 4);
                        g2.drawLine(x + 9, y + 6, x + 7, y + 4);
                    }
                    case IMPORT -> {
                        g2.drawRect(x + 2, y + 2, size - 4, size - 4);
                        g2.drawLine(x + 7, y + 4, x + 7, y + 9);
                        g2.drawLine(x + 5, y + 7, x + 7, y + 9);
                        g2.drawLine(x + 9, y + 7, x + 7, y + 9);
                    }
                    case LOGOUT -> {
                        // Garis vertikal bingkai keluar + panah ke kanan
                        g2.drawLine(x + 3, y + 2, x + 3, y + size - 2);
                        g2.drawLine(x + 3, y + 2, x + 7, y + 2);
                        g2.drawLine(x + 3, y + size - 2, x + 7, y + size - 2);
                        g2.drawLine(x + 6, y + size / 2, x + size - 2, y + size / 2);
                        g2.drawLine(x + size - 5, y + size / 2 - 3, x + size - 2, y + size / 2);
                        g2.drawLine(x + size - 5, y + size / 2 + 3, x + size - 2, y + size / 2);
                        break;
                    }
                }
                g2.dispose();
            }
        };
    }

    public static JButton createNavButton(String text, boolean active, ActionListener action) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
        btn.setForeground(active ? Color.WHITE : new Color(203, 213, 225));
        btn.setBackground(active ? SIDEBAR_ACTIVE : SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(9, 14, 9, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);

        if (!active) {
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(SIDEBAR_HOVER);
                    btn.setForeground(Color.WHITE);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    btn.setBackground(SIDEBAR_BG);
                    btn.setForeground(new Color(203, 213, 225));
                }
            });
        }
        return btn;
    }
}
