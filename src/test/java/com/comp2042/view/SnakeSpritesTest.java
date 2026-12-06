package com.comp2042.view;

import java.awt.Point;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks that Arena uses the same corner orientations as Classic. */
class SnakeSpritesTest {
    /** Covers the four ways the original turn sprite can join two cells. */
    @Test
    void rotatesEachOriginalCornerToItsConnectedSides() {
        Point corner = new Point(1, 1);
        Point left = new Point(0, 1);
        Point right = new Point(2, 1);
        Point up = new Point(1, 0);
        Point down = new Point(1, 2);
        assertEquals(0, SnakeSprites.cornerAngle(left, corner, down));
        assertEquals(90, SnakeSprites.cornerAngle(left, corner, up));
        assertEquals(180, SnakeSprites.cornerAngle(right, corner, up));
        assertEquals(270, SnakeSprites.cornerAngle(right, corner, down));
    }
}
