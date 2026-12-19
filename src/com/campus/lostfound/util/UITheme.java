package com.campus.lostfound.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Shared Swing styling constants and helper factory methods.
 */
public final class UITheme {
    public static final Color PRIMARY = new Color(30, 64, 175);       // Deep Indigo Blue
    public static final Color PRIMARY_LIGHT = new Color(59, 130, 246);
    public static final Color ACCENT = new Color(16, 185, 129);       // Emerald Green
    public static final Color DANGER = new Color(220, 38, 38);        // Red
    public static final Color WARNING = new Color(217, 119, 6);       // Amber
    public static final Color BG_LIGHT = new Color(243, 244, 246);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color TEXT_DARK = new Color(31, 41, 55);
    public static final Color TEXT_MUTED = new Color(107, 114, 128);

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BOLD_BODY_FONT = new Font("Segoe UI", Font.BOLD, 13);

    public static final String[] ITEM_CATEGORIES = {
            "Electronics", "ID Cards", "Books & Notes", "Bags", "Accessories",
            "Keys", "Clothing", "Sports Gear", "Other"
    };

    private UITheme() {
    }

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    public static JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(BOLD_BODY_FONT);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setRowHeight(26);
        table.getTableHeader().setFont(BOLD_BODY_FONT);
        table.getTableHeader().setBackground(new Color(229, 231, 235));
        table.getTableHeader().setForeground(TEXT_DARK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(229, 231, 235));
        table.setShowVerticalLines(false);
    }
}
