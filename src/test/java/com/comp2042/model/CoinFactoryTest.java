package com.comp2042.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks coin selection with known rolls. */
class CoinFactoryTest {
    /** Checks the two rolls involved in the original rainbow coin bug. */
    @Test
    void rollsOneAndTwoCreateDifferentCoinTypes() {
        Game game = new Game(4, 4, true, 'N');
        Obstacle obstacles = new Obstacle(4, 4);
        Snake snake = new Snake(4, 4, false, obstacles);
        CoinFactory factory = new CoinFactory();

        assertEquals(GoldCoin.class, factory.createForRoll(1, game, snake, obstacles).getClass());
        assertEquals(RainbowCoin.class, factory.createForRoll(2, game, snake, obstacles).getClass());
    }

    /** Checks that a silver coin roll falls back to a regular coin once an obstacle exists. */
    @Test
    void silverIsOnlyAvailableBeforeObstaclesArePlaced() {
        Game game = new Game(4, 4, true, 'N');
        Obstacle obstacles = new Obstacle(4, 4);
        Snake snake = new Snake(4, 4, false, obstacles);
        CoinFactory factory = new CoinFactory();

        Coin silver = factory.createForRoll(4, game, snake, obstacles);
        assertEquals(SilverCoin.class, silver.getClass());
        obstacles.newObstacles(snake, silver, 1);
        assertEquals(Coin.class, factory.createForRoll(4, game, snake, obstacles).getClass());
    }
}
