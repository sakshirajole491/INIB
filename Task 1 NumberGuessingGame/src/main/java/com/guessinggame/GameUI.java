package com.guessinggame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * GameUI builds and manages the Swing-based user interface.
 */
public class GameUI extends JFrame {

    private final GameLogic logic;

    private JComboBox<String> difficultyBox;
    private JTextField guessField;
    private JButton guessButton;
    private JButton playAgainButton;
    private JButton resetButton;
    private JLabel feedbackLabel;
    private JLabel attemptsLabel;
    private JLabel scoreLabel;
    private JLabel statsLabel;

    public GameUI(GameLogic logic) {
        this.logic = logic;
        initUI();
    }

    /**
     * Initialize the main window and layout components.
     */
    private void initUI() {
        setTitle("Number Guessing Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 420);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.setBackground(new Color(245, 245, 247));

        // Header
        JLabel title = new JLabel("Number Guessing Game");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(25, 25, 112));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(title, BorderLayout.NORTH);

        // Center panel for controls
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Difficulty
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        center.add(new JLabel("Difficulty:"), gbc);
        difficultyBox = new JComboBox<>(new String[] { "Easy (1-50)", "Medium (1-100)", "Hard (1-500)" });
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        center.add(difficultyBox, gbc);

        // Guess input
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        center.add(new JLabel("Your Guess:"), gbc);
        guessField = new JTextField();
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        center.add(guessField, gbc);

        // Buttons
        guessButton = new JButton("Guess");
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        center.add(guessButton, gbc);
        playAgainButton = new JButton("Play Again");
        gbc.gridx = 2;
        gbc.gridy = 2;
        center.add(playAgainButton, gbc);

        // Feedback
        feedbackLabel = new JLabel("Enter a number and press Guess.");
        feedbackLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        feedbackLabel.setForeground(new Color(50, 50, 50));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        center.add(feedbackLabel, gbc);

        // Stats area
        attemptsLabel = new JLabel();
        scoreLabel = new JLabel();
        statsLabel = new JLabel();
        updateInfoLabels();

        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 4, 4));
        statsPanel.setOpaque(false);
        statsPanel.add(attemptsLabel);
        statsPanel.add(scoreLabel);
        statsPanel.add(statsLabel);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        center.add(statsPanel, gbc);

        root.add(center, BorderLayout.CENTER);

        // Footer with reset button
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        resetButton = new JButton("Reset Game");
        footer.add(resetButton);
        root.add(footer, BorderLayout.SOUTH);

        add(root);

        // Hook actions
        attachListeners();
    }

    /**
     * Attach event listeners to interactive components.
     */
    private void attachListeners() {
        guessButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performGuess();
            }
        });

        playAgainButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startNewRound(false);
            }
        });

        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logic.resetStatistics();
                startNewRound(true);
            }
        });
    }

    /**
     * Start a new round. If fullReset is true, statistics were reset as well.
     * 
     * @param fullReset whether stats were reset externally
     */
    private void startNewRound(boolean fullReset) {
        GameLogic.Difficulty diff = selectedDifficulty();
        logic.startNewGame(diff);
        feedbackLabel.setText("New round started. Good luck!");
        guessField.setText("");
        updateInfoLabels();
        if (!fullReset) {
            // don't alter totalGames increment message
        }
    }

    /**
     * Perform the guess action: validate input, check guess, and update UI.
     */
    private void performGuess() {
        if (logic.isGameOver()) {
            JOptionPane.showMessageDialog(this, "Round finished. Click Play Again.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String text = guessField.getText().trim();
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            feedbackLabel.setText("Please enter a valid integer.");
            return;
        }

        if (value < logic.getMin() || value > logic.getMax()) {
            feedbackLabel.setText(String.format("Value out of range (%d - %d).", logic.getMin(), logic.getMax()));
            return;
        }

        GameLogic.GuessFeedback result = logic.checkGuess(value);
        switch (result) {
            case CORRECT:
                feedbackLabel.setText("Correct Guess! Congratulations!");
                JOptionPane.showMessageDialog(this,
                        String.format("Congratulations! You guessed correctly in %d attempts.\nScore: %d",
                                logic.getAttemptsUsed(), logic.calculateScore()),
                        "You Win", JOptionPane.INFORMATION_MESSAGE);
                break;
            case TOO_LOW:
                feedbackLabel.setText("Too Low");
                break;
            case TOO_HIGH:
                feedbackLabel.setText("Too High");
                break;
            case OUT_OF_RANGE:
                feedbackLabel.setText("Guess out of range.");
                break;
            case GAME_OVER:
                feedbackLabel.setText("Game Over");
                JOptionPane.showMessageDialog(this,
                        String.format("Game over. The correct number was %d.", logic.getSecretNumber()),
                        "Game Over", JOptionPane.ERROR_MESSAGE);
                break;
            default:
                feedbackLabel.setText("Unexpected result.");
        }

        updateInfoLabels();
    }

    /**
     * Update attempts, score, and statistics labels.
     */
    private void updateInfoLabels() {
        attemptsLabel.setText(String.format("Attempts: %d used / %d max (Remaining: %d)",
                logic.getAttemptsUsed(), logic.getMaxAttempts(), logic.getRemainingAttempts()));
        scoreLabel.setText(String.format("Current Score: %d", logic.calculateScore()));
        statsLabel.setText(String.format("Total: %d   Won: %d   Lost: %d   Best Score: %d",
                logic.getTotalGames(), logic.getGamesWon(), logic.getGamesLost(), logic.getBestScore()));
    }

    /**
     * Determine selected difficulty from UI.
     * 
     * @return difficulty enum
     */
    private GameLogic.Difficulty selectedDifficulty() {
        int idx = difficultyBox.getSelectedIndex();
        if (idx == 0)
            return GameLogic.Difficulty.EASY;
        if (idx == 1)
            return GameLogic.Difficulty.MEDIUM;
        return GameLogic.Difficulty.HARD;
    }
}
