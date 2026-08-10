package com.zoo.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class ZooTheme {
    public static final Color PRIMARY_DEEP_GREEN = new Color(27, 76, 27);
    public static final Color PRIMARY_LEAF_GREEN = new Color(76, 153, 76);
    public static final Color ACCENT_GOLD = new Color(255, 179, 71);
    public static final Color BACKGROUND_LIGHT = new Color(240, 255, 240);
    public static final Color PANEL_WHITE = new Color(255, 255, 255, 230);
    public static final Color TEXT_DARK = new Color(30, 30, 30);
    public static final Color TABLE_HEADER = new Color(46, 125, 50);
    public static final Color TABLE_ROW_ALT = new Color(224, 242, 224);

    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font SUBHEADER_FONT = new Font("Segoe UI", Font.PLAIN, 18);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    public static JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_LEAF_GREEN);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new RoundedBorder(10, PRIMARY_LEAF_GREEN));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(PRIMARY_DEEP_GREEN); }
            public void mouseExited(MouseEvent e) { button.setBackground(PRIMARY_LEAF_GREEN); }
        });
        return button;
    }

    public static void styleTable(JTable table) {
        table.setFont(TABLE_FONT);
        table.setForeground(TEXT_DARK);
        table.setRowHeight(25);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(ACCENT_GOLD);
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setFont(SUBHEADER_FONT);
        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ROW_ALT);
                }
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return c;
            }
        });
    }

    static class RoundedBorder implements Border {
        private int radius; private Color color;
        RoundedBorder(int radius, Color color) { this.radius = radius; this.color = color; }
        public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius, radius/2, radius); }
        public boolean isBorderOpaque() { return false; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Double(x, y, width-1, height-1, radius, radius));
            g2.dispose();
        }
    }

    public static ImageIcon createPawPrintIcon(int size) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ACCENT_GOLD);
        g2.fill(new RoundRectangle2D.Double(size*0.3, size*0.45, size*0.4, size*0.35, size*0.2, size*0.2));
        double toeSize = size * 0.2;
        g2.fill(new Ellipse2D.Double(size*0.15, size*0.2, toeSize, toeSize));
        g2.fill(new Ellipse2D.Double(size*0.4, size*0.1, toeSize, toeSize));
        g2.fill(new Ellipse2D.Double(size*0.65, size*0.2, toeSize, toeSize));
        g2.dispose();
        return new ImageIcon(img);
    }
}