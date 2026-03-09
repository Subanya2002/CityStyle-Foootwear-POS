package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UIUtils {
    public static final Color PRIMARY_NAVY = new Color(26, 37, 47);
    public static final Color ROYAL_BLUE = new Color(41, 128, 185);
    public static final Color EMERALD_GREEN = new Color(39, 174, 96);
    public static final Color CRIMSON_RED = new Color(192, 57, 43);
    public static final Color TEXT_WHITE = new Color(255, 255, 255);

    public static void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
    }

    public static void setupTableHeader(JTable table) {
        JTableHeader h = table.getTableHeader();
        h.setOpaque(true);
        h.setBackground(new Color(210, 220, 230));
        h.setForeground(new Color(33, 47, 61));
        h.setFont(new Font("Segoe UI", Font.BOLD, 14));

        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setForeground(new Color(30, 40, 50));
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        table.setSelectionBackground(new Color(200, 220, 240));
        table.setSelectionForeground(Color.BLACK);
    }
}


