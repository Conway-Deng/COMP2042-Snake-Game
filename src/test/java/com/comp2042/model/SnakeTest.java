package com.comp2042.model;

import java.awt.Point;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Checks movement at the edges of the board. */
class SnakeTest {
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
}
