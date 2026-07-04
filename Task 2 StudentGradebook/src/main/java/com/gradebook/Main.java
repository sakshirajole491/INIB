package com.gradebook;

import javax.swing.*;

/**
 * Application entry point for the Student Gradebook Management System.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            StudentManager manager = new StudentManager();
            DashboardUI ui = new DashboardUI(manager);
            ui.setVisible(true);
        });
    }
}
