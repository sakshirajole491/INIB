package com.guessinggame;

import java.util.Random;

/**
 * GameLogic encapsulates the core game state and rules for the Number Guessing Game.
 */
public class GameLogic {

    public enum Difficulty { EASY, MEDIUM, HARD }

    public enum GuessFeedback { TOO_LOW, TOO_HIGH, CORRECT, GAME_OVER, OUT_OF_RANGE }

    private int min;
    private int max;
    private int secretNumber;
    private final int maxAttempts = 10;
    private int attemptsUsed;
    private boolean gameOver;

    // Statistics
    private int totalGames;
    private int gamesWon;
    private int gamesLost;
    private int bestScore; // higher is better

    private final Random rng = new Random();

    public GameLogic() {
        // default start
        startNewGame(Difficulty.MEDIUM);
    }

    /**
     * Start a new round with the given difficulty.
     * @param difficulty chosen difficulty level
     */
    public void startNewGame(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                min = 1; max = 50; break;
            case MEDIUM:
                min = 1; max = 100; break;
            case HARD:
                min = 1; max = 500; break;
            default:
                min = 1; max = 100;
        }
        secretNumber = rng.nextInt(max - min + 1) + min;
        attemptsUsed = 0;
        gameOver = false;
        totalGames++;
    }

    /**
     * Checks a player's guess and advances attempt count.
     * @param guess player's numeric guess
     * @return feedback enum indicating result
     */
    public GuessFeedback checkGuess(int guess) {
        if (gameOver) return GuessFeedback.GAME_OVER;
        if (guess < min || guess > max) return GuessFeedback.OUT_OF_RANGE;

        attemptsUsed++;
        if (guess == secretNumber) {
            gameOver = true;
            gamesWon++;
            int score = calculateScore();
            if (score > bestScore) bestScore = score;
            return GuessFeedback.CORRECT;
        }

        if (attemptsUsed >= maxAttempts) {
            gameOver = true;
            gamesLost++;
            return GuessFeedback.GAME_OVER;
        }

        if (guess < secretNumber) return GuessFeedback.TOO_LOW;
        return GuessFeedback.TOO_HIGH;
    }

    /**
     * Calculates current score based on remaining attempts.
     * @return computed score
     */
    public int calculateScore() {
        int remaining = Math.max(0, maxAttempts - attemptsUsed);
        return remaining * 10; // simple scoring: 10 points per remaining attempt
    }

    public int getSecretNumber() { return secretNumber; }
    public int getMin() { return min; }
    public int getMax() { return max; }
    public int getAttemptsUsed() { return attemptsUsed; }
    public int getRemainingAttempts() { return Math.max(0, maxAttempts - attemptsUsed); }
    public int getMaxAttempts() { return maxAttempts; }
    public boolean isGameOver() { return gameOver; }

    // Statistics getters
    public int getTotalGames() { return totalGames; }
    public int getGamesWon() { return gamesWon; }
    public int getGamesLost() { return gamesLost; }
    public int getBestScore() { return bestScore; }

    /**
     * Reset all tracked statistics.
     */
    public void resetStatistics() {
        totalGames = 0;
        gamesWon = 0;
        gamesLost = 0;
        bestScore = 0;
    }
}
