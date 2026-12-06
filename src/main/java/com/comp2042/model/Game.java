package com.comp2042.model;

/** Stores the settings and progress of the current game. */
public class Game {
    /** Number of distinct training coins needed to unlock the arena. */
    public static final int TRAINING_COINS = 5;
    private int width;
    private int height;
    private int score;
    private int maxScore;
    private boolean arenaUnlocked;
    private double multiplier;
    private int scorePoints;
    private double speed;
    private boolean powerUp;
    private boolean noBorder;

    /**
     * Starts a game with zero score and room for the initial two-cell snake.
     * @param x board width in cells
     * @param y board height in cells
     * @param powerUp whether special coins can spawn
     * @param difficulty E for easy, N for normal or H for hard
     */
    public Game(int x, int y, boolean powerUp, char difficulty) {
        if (difficulty == 'E') {
            speed = 8.5;
            noBorder = true;
        } else if (difficulty == 'N') {
            speed = 8.5;
            noBorder = false;
        } else if (difficulty == 'H') {
            speed = 13;
            noBorder = false;
        }
        width = x;
        height = y;
        maxScore = x * y - 2;
        this.powerUp = powerUp;
        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    /**
     * Checks the collected coin count against the active round target.
     * @return true once the target is reached
     */
    public boolean gameWon() {
        return score >= maxScore;
    }

    /** Counts a collected coin and unlocks the arena when training is finished. */
    public void incScore() {
        score++;
        if (score >= TRAINING_COINS) {
            arenaUnlocked = true;
        }
    }

    /**
     * Reports progress in the five-coin series, including after a Classic retry.
     * @return how many training coins have been collected, capped at five
     */
    public int getTrainingCoinsCollected() {
        return arenaUnlocked ? TRAINING_COINS : score;
    }

    /**
     * Reports whether this session may move on to Level 2.
     * @return whether the first five training coins were collected in one round
     */
    public boolean isArenaUnlocked() {
        return arenaUnlocked;
    }

    /**
     * Lowers the win target when obstacles take up board cells.
     * @param num number of newly blocked cells
     */
    public void decMaxScore(int num) {
        this.maxScore -= num;
    }

    /**
     * Provides the horizontal size of the board.
     * @return width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * Provides the vertical size of the board.
     * @return height in cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * Clears the points and collected coin count, and restores the win target for a board without obstacles.
     */
    public void resetScore() {
        maxScore = width * height - 2;
        score = 0;
        scorePoints = 0;
    }

    /**
     * Provides the cell size used when drawing the board.
     * @return pixels per cell before full-screen scaling
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Adds a coin's points to the displayed score.
     * @param n points to add
     */
    public void addPoints(int n) {
        scorePoints += n;
    }

    /**
     * Provides the score shown to the player.
     * @return total points earned
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Reports whether the game allows special coins.
     * @return true if special coins can be selected
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Provides the normal movement rate for this difficulty.
     * @return the base rate passed to the game timeline
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Reports whether the difficulty allows crossing the board edge.
     * @return true if the snake can wrap without a coin bonus
     */
    public boolean isNoBorder() {
        return noBorder;
    }
}
