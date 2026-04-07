package com.placement.tracker;

import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.placement.tracker.db.DatabaseHelper;
import com.placement.tracker.ui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MainRunner {
    public static void main(String[] args) {
        // Initialize FlatLaf
        try {
            UIManager.setLookAndFeel(new FlatMacDarkLaf());
            // Global overrides to make it look even cleaner
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("ProgressBar.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        // MySQL Database Connection Check (manual schema creation)
        DatabaseHelper.initDatabase();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
