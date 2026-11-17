package com.comp2042.model;

import java.awt.Point;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SnakeTest {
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
