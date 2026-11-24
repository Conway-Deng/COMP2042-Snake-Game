package com.comp2042.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CoinFactoryTest {
    @Test
    void rollsOneAndTwoCreateDifferentCoinTypes() {
        Game game = new Game(4, 4, true, 'N');
        Obstacle obstacles = new Obstacle(4, 4);
        Snake snake = new Snake(4, 4, false, obstacles);
        CoinFactory factory = new CoinFactory();

        assertEquals(GoldCoin.class, factory.createForRoll(1, game, snake, obstacles).getClass());
        assertEquals(RainbowCoin.class, factory.createForRoll(2, game, snake, obstacles).getClass());
    }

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
