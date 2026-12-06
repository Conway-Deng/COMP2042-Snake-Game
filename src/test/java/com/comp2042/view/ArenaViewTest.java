package com.comp2042.view;

import java.awt.Point;
import java.util.List;
import javafx.geometry.Point2D;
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

    @Test
    void playerAndCameraShareTheSamePositionBetweenCells() {
        SnakeMotion previous = SnakeMotion.settled(List.of(new Point(19, 10), new Point(20, 10)));
        SnakeMotion moved = previous.updated(List.of(new Point(20, 10), new Point(21, 10)), 1, false);
        Point2D head = moved.position(1, moved.progress(55_000_001));
        assertEquals(new Point2D(20.5, 10), head);
        assertEquals(10.5, ArenaView.viewportStart(head.getX()));
        assertEquals(new Point2D(21, 10), moved.position(1, moved.progress(110_000_001)));
    }
}
