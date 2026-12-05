package com.comp2042.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ArenaViewTest {
    @Test
    void viewportTracksThePlayerNearTheMiddle() {
        assertEquals(10, ArenaView.viewportStart(20));
        assertEquals(11, ArenaView.viewportStart(21));
    }

    @Test
    void viewportKeepsTenCellsOnEachSideAtTheMapEdges() {
        assertEquals(-10, ArenaView.viewportStart(0));
        assertEquals(-3, ArenaView.viewportStart(7));
        assertEquals(29, ArenaView.viewportStart(39));
    }
}
