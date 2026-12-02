package com.comp2042.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Checks coin selection and rewards with known rolls. */
class CoinFactoryTest {
    private final Game game = new Game(4, 4, true, 'N');
    private final Obstacle obstacles = new Obstacle(4, 4);
    private final Snake snake = new Snake(4, 4, false, obstacles);
    private final CoinFactory factory = new CoinFactory();

    /** Checks the two rolls involved in the original rainbow coin bug. */
    @Test
    void rollsOneAndTwoCreateDifferentCoinTypes() {
        assertEquals(GoldCoin.class, factory.createForRoll(1, game, snake, obstacles).getClass());
        assertEquals(RainbowCoin.class, factory.createForRoll(2, game, snake, obstacles).getClass());
    }

    /** Checks that a silver coin roll falls back to a regular coin once an obstacle exists. */
    @Test
    void silverIsOnlyAvailableBeforeObstaclesArePlaced() {
        Coin silver = factory.createForRoll(4, game, snake, obstacles);
        assertEquals(SilverCoin.class, silver.getClass());
        obstacles.newObstacles(snake, silver, 1);
        assertEquals(Coin.class, factory.createForRoll(4, game, snake, obstacles).getClass());
    }

    /** Regular and gold pickups clear temporary movement effects and award their own points. */
    @Test
    void regularAndGoldHaveNoMovementBonus() {
        Coin regular = factory.createForRoll(0, game, snake, obstacles);
        Coin gold = factory.createForRoll(1, game, snake, obstacles);
        assertEquals(5, regular.getPoints());
        assertEquals(15, gold.getPoints());
        assertEquals(0.0, regular.getSpeedBonus());
        assertEquals(0.0, gold.getSpeedBonus());
        assertFalse(regular.allowsBorderCrossing());
        assertFalse(gold.allowsBorderCrossing());
        assertFalse(regular.addsObstacles());
        assertFalse(gold.addsObstacles());
    }

    /** A speed boost and a border pass affect different movement rules. */
    @Test
    void rainbowBoostsSpeedAndBlueAllowsWrapping() {
        Coin rainbow = factory.createForRoll(2, game, snake, obstacles);
        Coin blue = factory.createForRoll(3, game, snake, obstacles);
        assertEquals(5.0, rainbow.getSpeedBonus());
        assertFalse(rainbow.allowsBorderCrossing());
        assertTrue(blue.allowsBorderCrossing());
        assertEquals(0.0, blue.getSpeedBonus());
        assertFalse(rainbow.addsObstacles());
        assertFalse(blue.addsObstacles());
    }

    /** Once obstacles exist, the fallback coin must not request more walls. */
    @Test
    void silverAddsWallsAndItsFallbackDoesNot() {
        Coin silver = factory.createForRoll(4, game, snake, obstacles);
        assertTrue(silver.addsObstacles());
        assertFalse(silver.allowsBorderCrossing());
        assertEquals(0.0, silver.getSpeedBonus());
        obstacles.newObstacles(snake, silver, 1);
        Coin fallback = factory.createForRoll(4, game, snake, obstacles);
        assertFalse(fallback.addsObstacles());
    }
}
