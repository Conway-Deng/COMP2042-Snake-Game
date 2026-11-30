package com.comp2042.model;

import java.util.Random;

/** Chooses and creates the coin for the next turn. */
public class CoinFactory {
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
