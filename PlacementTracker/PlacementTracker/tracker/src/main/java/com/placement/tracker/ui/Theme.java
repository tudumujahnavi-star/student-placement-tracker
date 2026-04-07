package com.placement.tracker.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;

public class Theme {
    public static final Color PRIMARY_COLOR = new Color(99, 102, 241);   // Elegant Indigo
    public static final Color SECONDARY_COLOR = new Color(24, 24, 27); // Dark Background
    public static final Color WHITE = new Color(39, 39, 42); // Card Background for Dark Mode
    public static final Color TEXT_DARK = new Color(244, 244, 245); // Zinc-100 Text
    
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_HEADER = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_NORMAL = new Font("SansSerif", Font.PLAIN, 15);

    public static void styleButton(JButton btn) {
        btn.setBackground(PRIMARY_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_HEADER);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }
    
    public static void styleLabel(JLabel lbl) {
        lbl.setFont(FONT_HEADER);
        lbl.setForeground(TEXT_DARK);
    }

    public static void styleTitle(JLabel lbl) {
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(PRIMARY_COLOR);
    }

    public static void styleTextField(JTextField tf) {
        tf.setFont(FONT_NORMAL);
        tf.setBackground(new Color(63, 63, 70));
        tf.setForeground(TEXT_DARK);
        tf.setCaretColor(TEXT_DARK);
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(FONT_NORMAL);
        table.setBackground(WHITE);
        table.setForeground(TEXT_DARK);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 15));
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(67, 56, 202));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
    }

    public static void styleCard(javax.swing.JPanel panel) {
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new Color(63, 63, 70), 1, true),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
    }

    public static void styleChart(org.jfree.chart.JFreeChart chart) {
        chart.setBackgroundPaint(WHITE);
        chart.getPlot().setBackgroundPaint(WHITE);
        chart.getPlot().setOutlineVisible(false);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 16));
        chart.getTitle().setPaint(TEXT_DARK);
        
        if (chart.getPlot() instanceof org.jfree.chart.plot.PiePlot) {
            org.jfree.chart.plot.PiePlot<?> plot = (org.jfree.chart.plot.PiePlot<?>) chart.getPlot();
            plot.setLabelFont(new Font("SansSerif", Font.PLAIN, 12));
            plot.setLabelBackgroundPaint(new Color(63, 63, 70));
            plot.setLabelPaint(TEXT_DARK);
            plot.setLabelOutlinePaint(null);
            plot.setLabelShadowPaint(null);
            plot.setShadowPaint(null);
            plot.setSectionOutlinesVisible(false);
            plot.setBackgroundPaint(WHITE);
        }
    }
}
