package com.comp2042.model;

import java.awt.Point;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Checks growth, body collisions and movement at the edges of the board. */
class SnakeTest {
    private static final int SIZE = 6;

    /** Checks the last legal position and the result of moving one step beyond the wall. */
    @Test
    void normalSnakeStopsAtTheWall() {
        Snake snake = new Snake(4, 4, false, new Obstacle(4, 4));
        snake.move('L');
        snake.move('L');
        assertEquals(new Point(0, 2), snake.getHead());
        assertFalse(snake.getDead());
        snake.move('L');
        assertTrue(snake.getDead());
        assertEquals(new Point(0, 2), snake.getHead());
    }

    /** Checks that crossing the left edge moves the head to the right edge. */
    @Test
    void easySnakeWrapsAtTheLeftEdge() {
        Snake snake = new Snake(4, 4, true, new Obstacle(4, 4));
        snake.move('L');
        snake.move('L');
        snake.move('L');
        assertFalse(snake.getDead());
        assertEquals(new Point(3, 2), snake.getHead());
    }

    /** A pickup keeps the old tail; the following empty step moves the tail on. */
    @Test
    void pickupGrowsTheSnakeOnce() {
        Snake snake = new Snake(SIZE, SIZE, false, new Obstacle(SIZE, SIZE));
        assertEquals(1, snake.getBody().size()); // The head is stored separately.
        eatAt(snake, 'L', 2, 3);
        assertEquals(2, snake.getBody().size());
        assertEquals(new Point(4, 3), snake.getBody().get(0));

        Coin nextCoin = coinAt(snake, 0, 0);
        snake.move('L');
        assertFalse(snake.ateCoin(nextCoin));
        assertEquals(2, snake.getBody().size());
        assertEquals(new Point(3, 3), snake.getBody().get(0));
    }

    /** A legal sequence of turns still ends the round if the head enters the body. */
    @Test
    void turningIntoAMiddleSegmentEndsTheRound() {
        Snake snake = new Snake(SIZE, SIZE, false, new Obstacle(SIZE, SIZE));
        eatAt(snake, 'L', 2, 3);
        eatAt(snake, 'D', 2, 4);
        eatAt(snake, 'R', 3, 4);
        assertFalse(snake.getDead());

        snake.move('U'); // (3, 3) is still occupied by a middle segment.
        assertTrue(snake.getDead());
        assertEquals(new Point(3, 4), snake.getHead());
    }

    /** The same turn is safe when the destination is the tail that moves away. */
    @Test
    void movingIntoTheDepartingTailIsSafe() {
        Snake snake = new Snake(SIZE, SIZE, false, new Obstacle(SIZE, SIZE));
        eatAt(snake, 'L', 2, 3);
        eatAt(snake, 'D', 2, 4);
        Coin uneatenCoin = coinAt(snake, 0, 0);
        snake.move('R');
        assertFalse(snake.ateCoin(uneatenCoin));
        Point oldTail = snake.getBody().get(0);
        assertEquals(new Point(3, 3), oldTail);

        snake.move('U');
        assertFalse(snake.getDead());
        assertFalse(snake.ateCoin(uneatenCoin));
        assertEquals(oldTail, snake.getHead());
        assertFalse(snake.getBody().contains(oldTail));
    }

    /**
     * Moves the snake onto a coin at a known free cell.
     * @param snake snake under test
     * @param direction next movement direction
     * @param x coin column
     * @param y coin row
     */
    private void eatAt(Snake snake, char direction, int x, int y) {
        Coin coin = coinAt(snake, x, y);
        snake.move(direction);
        assertFalse(snake.getDead());
        assertTrue(snake.ateCoin(coin));
    }

    /**
     * Gives the real coin constructor one possible spawn cell on a separate placement board.
     * @param snake snake whose occupied cells are also excluded
     * @param x column to leave free
     * @param y row to leave free
     * @return a regular coin at the requested position
     */
    private Coin coinAt(Snake snake, int x, int y) {
        Obstacle placement = new Obstacle(SIZE, SIZE);
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                if (column != x || row != y) {
                    placement.add(new Point(column, row));
                }
            }
        }
        return new Coin(SIZE, SIZE, snake, placement);
    }
}
