package com.comp2042.view;

import java.awt.Point;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks the rotation used to draw a tail and its neighbouring body cell. */
class GameViewTest {
    /** The row above the top edge is the bottom row. */
    @Test
    void tailPointsUpAcrossTheTopEdge() {
        assertEquals(0, GameView.tailAngle(new Point(10, 5), new Point(10, 4)));
        assertEquals(0, GameView.tailAngle(new Point(10, 0), new Point(10, 19)));
    }

    /** The row below the bottom edge is the top row. */
    @Test
    void tailPointsDownAcrossTheBottomEdge() {
        assertEquals(180, GameView.tailAngle(new Point(10, 4), new Point(10, 5)));
        assertEquals(180, GameView.tailAngle(new Point(10, 19), new Point(10, 0)));
    }

    /** The column to the left of the first column is the last column. */
    @Test
    void tailPointsLeftAcrossTheLeftEdge() {
        assertEquals(270, GameView.tailAngle(new Point(5, 10), new Point(4, 10)));
        assertEquals(270, GameView.tailAngle(new Point(0, 10), new Point(19, 10)));
    }

    /** The column to the right of the last column is the first column. */
    @Test
    void tailPointsRightAcrossTheRightEdge() {
        assertEquals(90, GameView.tailAngle(new Point(4, 10), new Point(5, 10)));
        assertEquals(90, GameView.tailAngle(new Point(19, 10), new Point(0, 10)));
    }
}
