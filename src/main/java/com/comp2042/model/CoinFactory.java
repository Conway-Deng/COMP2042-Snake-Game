package com.comp2042.model;

import java.util.Random;

/** Chooses and creates the coin for the next turn. */
public class CoinFactory {
    private final Random random = new Random();

    /**
     * Creates a coin for the current game.
     * @param game board dimensions and special coin setting
     * @param snake current snake, whose cells must stay free of coins
     * @param obstacles currently blocked cells
     * @return a coin at a free cell
     */
    public Coin create(Game game, Snake snake, Obstacle obstacles) {
        int roll = game.isPowerUp() ? random.nextInt(12) : 0;
        return createForRoll(roll, game, snake, obstacles);
    }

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
