package com.guessinggame;

import javax.swing.*;

/**
 * Main launcher for the Number Guessing Game application.
 */
public class Main {

    /**
     * Entry point. Initializes logic and UI on the Swing thread.
     * 
     * @param args command line args (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            GameLogic logic = new GameLogic();
            GameUI ui = new GameUI(logic);
            ui.setVisible(true);
        });
    }
}
