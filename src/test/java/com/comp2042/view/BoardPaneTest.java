package com.comp2042.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies the aspect ratio used as the window changes shape. */
class BoardPaneTest {
    @Test
    void widthConstrainsTheBoardInATallWindow() {
        assertEquals(20.0, BoardPane.fitCellSize(220, 500, 11, 8));
    }

    @Test
    void heightConstrainsTheBoardInAWideWindow() {
        assertEquals(25.0, BoardPane.fitCellSize(800, 200, 11, 8));
    }

    @Test
    void aCollapsedRegionHasNoDrawingArea() {
        assertEquals(0.0, BoardPane.fitCellSize(500, -2, 20, 20));
    }
}
