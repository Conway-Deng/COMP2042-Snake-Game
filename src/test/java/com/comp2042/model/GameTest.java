package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests the score displayed for a game. */
class GameTest {
    /** Confirms that awarded points are visible and a restart resets them to zero. */
    @Test
    void resetClearsThePointsEarnedDuringPlay() {
        Game game = new Game(20, 20, true, 'N');

        game.addPoints(5);
        assertEquals(5, game.getScorePoints());

        game.resetScore();
        assertEquals(0, game.getScorePoints());
    }
}
