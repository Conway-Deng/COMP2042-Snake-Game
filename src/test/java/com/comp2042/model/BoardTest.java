package com.comp2042.model;

import java.awt.Point;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;

/** Checks obstacle placement, board capacity and restart rules. */
class BoardTest {
    /** Checks that placing obstacles on a nearly full board preserves one valid cell for the coin. */
    @Test
    @Timeout(2)
    void almostFullBoardKeepsObstaclesUniqueAndLeavesACoinCell() {
        Obstacle obstacles = new Obstacle(4, 4);
        Snake snake = new Snake(4, 4, false, obstacles);
        Coin coin = new Coin(4, 4, snake, obstacles);
        obstacles.newObstacles(snake, coin, 50);

        assertEquals(13, obstacles.size());
        assertEquals(13, new HashSet<>(obstacles.getObstacles()).size());
        for (Point cell : obstacles.getObstacles()) {
            assertTrue(cell.x >= 0 && cell.x < 4 && cell.y >= 0 && cell.y < 4);
            assertNotEquals(snake.getHead(), cell);
            assertFalse(snake.getBody().contains(cell));
            assertNotEquals(coin.getPos(), cell);
        }
        assertEquals(coin.getPos(), new Coin(4, 4, snake, obstacles).getPos());
    }

    /** Checks the win threshold before and after resetting the board. */
    @Test
    void obstacleCountChangesTheWinTargetUntilRestart() {
        Game game = new Game(4, 4, true, 'N');
        game.decMaxScore(3);
        collect(game, 10);
        assertFalse(game.gameWon());
        game.incScore();
        assertTrue(game.gameWon());
        game.resetScore();
        collect(game, 13);
        assertFalse(game.gameWon());
        game.incScore();
        assertTrue(game.gameWon());
    }

    /**
     * Simulates collecting several coins to exercise the win counter.
     * @param game the game whose counter to advance
     * @param count number of coins to count
     */
    private void collect(Game game, int count) {
        for (int i = 0; i < count; i++) {
            game.incScore();
        }
    }
}
