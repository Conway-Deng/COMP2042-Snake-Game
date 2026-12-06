package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the Classic training sequence and the Arena unlock. */
class LevelProgressTest {
    /** Checks that all original colours are offered and silver is last. */
    @Test
    void unlocksAfterAllFiveOriginalCoinColours() {
        Game game = new Game(20, 20, true, 'N');
        Obstacle walls = new Obstacle(20, 20);
        Snake snake = new Snake(20, 20, false, walls);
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
