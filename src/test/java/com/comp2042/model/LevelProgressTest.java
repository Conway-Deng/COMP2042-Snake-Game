package com.comp2042.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the Classic training sequence and the Arena unlock. */
class LevelProgressTest {
    /**
     * Checks the original difficulty settings and the five-coin unlock on all three options.
     * @param difficulty teacher's difficulty code
     * @param speed expected movement rate
     * @param wraps expected default ability to cross the outer edge
     */
    @ParameterizedTest
    @CsvSource({"E, 8.5, true", "N, 8.5, false", "H, 13, false"})
    void unlocksAfterAllFiveOriginalCoinColoursOnEachDifficulty(char difficulty, double speed, boolean wraps) {
        Game game = new Game(20, 20, true, difficulty);
        Obstacle walls = new Obstacle(20, 20);
        Snake snake = new Snake(20, 20, game.isNoBorder(), walls);
        assertEquals(speed, game.getSpeed());
        assertEquals(wraps, game.isNoBorder());
        CoinFactory factory = new CoinFactory();
        for (var type : List.of(Coin.class, GoldCoin.class, BlueCoin.class, RainbowCoin.class, SilverCoin.class)) {
            assertFalse(game.isArenaUnlocked());
            Coin coin = factory.createForProgress(game, snake, walls);
            assertEquals(type, coin.getClass());
            assertFalse(snake.occupies(coin.getPos()));
            game.incScore();
        }
        assertTrue(game.isArenaUnlocked());
        assertFalse(game.gameWon());
        assertEquals(5, game.getTrainingCoinsCollected());
        assertNotNull(factory.createForProgress(game, snake, walls));
        game.incScore();
        assertEquals(5, game.getTrainingCoinsCollected());
    }

    /** Checks that an incomplete attempt restarts and a completed unlock is kept. */
    @Test
    void onlyKeepsACompletedUnlockOnClassicRetry() {
        Game game = new Game(20, 20, true, 'N');
        game.incScore();
        game.resetScore();
        assertFalse(game.isArenaUnlocked());
        assertEquals(0, game.getTrainingCoinsCollected());
        for (int i = 0; i < Game.TRAINING_COINS; i++) {
            game.incScore();
        }
        game.resetScore();
        assertTrue(game.isArenaUnlocked());
        assertEquals(Game.TRAINING_COINS, game.getTrainingCoinsCollected());
        assertEquals(0, game.getScorePoints());
    }
}
