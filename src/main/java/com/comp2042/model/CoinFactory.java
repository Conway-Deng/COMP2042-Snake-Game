package com.comp2042.model;

import java.util.Random;

/** Chooses and creates the coin for the next turn. */
public class CoinFactory {
    private static final int[] TRAINING_ROLLS = {0, 1, 3, 2, 4};
    private final Random random = new Random();

    /**
     * Chooses a coin for the current game and places it in a free cell.
     * @param game the game settings that control board size and special coins
     * @param snake the snake whose occupied cells are excluded
     * @param obstacles the blocked cells excluded from placement
     * @return the new coin
     */
    public Coin create(Game game, Snake snake, Obstacle obstacles) {
        int roll = game.isPowerUp() ? random.nextInt(12) : 0;
        return createForRoll(roll, game, snake, obstacles);
    }

    /**
     * Places the next training colour in a random free cell. Silver comes last so
     * the wall effect begins after the other colours have been collected.
     * @param game board settings and number of training coins already collected
     * @param snake snake occupying part of the board
     * @param obstacles walls occupying part of the board
     * @return the next training colour, or a normal random selection after unlocking
     */
    public Coin createForProgress(Game game, Snake snake, Obstacle obstacles) {
        if (game.isArenaUnlocked()) {
            return create(game, snake, obstacles);
        }
        return createForRoll(TRAINING_ROLLS[game.getTrainingCoinsCollected()], game, snake, obstacles);
    }

    /**
     * Creates the coin for a known roll so that the selection rules can be tested without random odds.
     * @param roll the value used to choose the coin type
     * @param game the game that supplies the board dimensions
     * @param snake the snake whose occupied cells are excluded
     * @param obstacles the blocked cells and the condition for spawning a silver coin
     * @return the selected coin in a free cell
     */
    Coin createForRoll(int roll, Game game, Snake snake, Obstacle obstacles) {
        int width = game.getWidth();
        int height = game.getHeight();
        return switch (roll) {
            case 1 -> new GoldCoin(width, height, snake, obstacles);
            case 2 -> new RainbowCoin(width, height, snake, obstacles);
            case 3 -> new BlueCoin(width, height, snake, obstacles);
            case 4 -> obstacles.size() == 0
                    ? new SilverCoin(width, height, snake, obstacles)
                    : new Coin(width, height, snake, obstacles);
            default -> new Coin(width, height, snake, obstacles);
        };
    }
}
