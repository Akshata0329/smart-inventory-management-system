package com.inventory.utils;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Common Theme UI Constants and styling helpers.
 * Defines professional color palettes, typography, and standard component decors.
 */
public class ThemeConstants {

    // Theme Color Palette
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);      // Slate 900 / Dark Navy
    public static final Color SIDEBAR_ACTIVE = new Color(30, 41, 59);  // Slate 800
    public static final Color CONTENT_BG = new Color(248, 250, 252);   // Slate 50 / Light Grayish Blue
    
    public static final Color ACCENT_BLUE = new Color(37, 99, 235);    // Blue 600 / Primary Accent
    public static final Color HOVER_BLUE = new Color(29, 78, 216);     // Blue 700
    public static final Color LIGHT_BLUE = new Color(219, 234, 254);   // Blue 100
    
    public static final Color TEXT_DARK = new Color(15, 23, 42);       // Slate 900
    public static final Color TEXT_MUTED = new Color(100, 116, 139);   // Slate 500
    
    // Status Color Coding
    public static final Color COLOR_SUCCESS = new Color(22, 163, 74);  // Green 600
    public static final Color COLOR_WARNING = new Color(234, 88, 12);  // Orange 600
    public static final Color COLOR_DANGER = new Color(220, 38, 38);   // Red 600
    public static final Color COLOR_INFO = new Color(37, 99, 235);     // Blue 600

    // Typography
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);

    // Common Borders
    public static final Border BORDER_CARD = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1), // Slate 200
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
    );
    
    public static final Border BORDER_INPUT = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1), // Slate 300
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
    );

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1), // Slate 300
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_DARK);
    }

    /**
     * Styles a standard JButton with custom flat painting and hover effects to guarantee high contrast.
     */
    public static void styleButton(JButton button, Color bg, Color fg) {
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(fg);
        button.setBackground(bg);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));

        // Use custom basic button UI delegate to bypass Windows native theme borders/backgrounds
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(java.awt.Graphics g, javax.swing.JComponent c) {
                JButton b = (JButton) c;
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw background
                if (!b.isEnabled()) {
                    g2.setColor(new Color(226, 232, 240)); // Muted Slate 200
                } else if (b.getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else if (b.getModel().isRollover()) {
                    g2.setColor(bg.equals(ACCENT_BLUE) ? HOVER_BLUE : bg.darker());
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 6, 6);
                g2.dispose();
                
                super.paint(g, c);
            }
        });
    }

    /**
     * Styles a Primary Button: Blue background with White bold text.
     */
    public static void stylePrimaryButton(JButton button) {
        styleButton(button, ACCENT_BLUE, Color.WHITE);
    }

    /**
     * Styles a Secondary Button: Light Gray background with Black text.
     */
    public static void styleSecondaryButton(JButton button) {
        styleButton(button, new Color(229, 231, 235), Color.BLACK); // #E5E7EB
    }

    /**
     * Styles a Success Button: Green background with White text.
     */
    public static void styleSuccessButton(JButton button) {
        styleButton(button, COLOR_SUCCESS, Color.WHITE); // #16A34A
    }

    /**
     * Styles a Danger Button: Red background with White text.
     */
    public static void styleDangerButton(JButton button) {
        styleButton(button, COLOR_DANGER, Color.WHITE); // #DC2626
    }

    /**
     * Decorates JTables with alternate rows, padding, and clean headers.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setGridColor(new Color(241, 245, 249)); // Slate 100 grid lines
        table.setSelectionBackground(LIGHT_BLUE);
        table.setSelectionForeground(TEXT_DARK);
        table.setShowGrid(true);

        // Header Styling
        table.getTableHeader().setFont(FONT_BODY_BOLD);
        table.getTableHeader().setBackground(new Color(241, 245, 249)); // Slate 100
        table.getTableHeader().setForeground(TEXT_DARK);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(203, 213, 225)));

        // Cell Renderer for alternate row coloring and padding
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                if (s) {
                    comp.setBackground(LIGHT_BLUE);
                    comp.setForeground(TEXT_DARK);
                } else {
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    comp.setForeground(TEXT_DARK);
                }
                // Add left padding
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return comp;
            }
        });
    }

    /**
     * Formats decimal currency values to Indian Rupee (₹) format with comma separators.
     */
    public static String formatRupee(double amount) {
        return String.format("₹%,.2f", amount);
    }
}
