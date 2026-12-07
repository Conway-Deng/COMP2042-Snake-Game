package com.comp2042.view;

import com.comp2042.model.Arena;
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
        Point2D head = moved.headPosition(moved.progress(60_000_001));
        assertEquals(new Point2D(20.5, 10), head);
        assertEquals(10.5, ArenaView.viewportStart(head.getX()));
        assertEquals(new Point2D(21, 10), moved.headPosition(moved.progress(120_000_001)));
    }

    @Test
    void aTurnMovesTheConnectedPoseAsOneShapeInAllDirections() {
        for (Point direction : List.of(new Point(1, 0), new Point(-1, 0), new Point(0, 1), new Point(0, -1))) {
            Point corner = new Point(10, 10);
            Point previous = new Point(10 - direction.y, 10 + direction.x);
            Point newHead = new Point(10 + direction.x, 10 + direction.y);
            SnakeMotion before = SnakeMotion.settled(List.of(previous, corner));
            SnakeMotion after = before.updated(List.of(corner, newHead), 1, false);

            Point2D offset = after.offset(.5);
            Point2D tail = new Point2D(corner.x, corner.y).add(offset);
            Point2D head = after.headPosition(.5);
            assertEquals((double) direction.x, head.getX() - tail.getX());
            assertEquals((double) direction.y, head.getY() - tail.getY());
        }
    }

    @Test
    void aNewMoveStartsFromTheCurrentlyDrawnHeadIfTheLastMoveIsStillAnimating() {
        SnakeMotion before = SnakeMotion.settled(List.of(new Point(8, 10), new Point(9, 10)));
        SnakeMotion first = before.updated(List.of(new Point(9, 10), new Point(10, 10)), 1, false);
        long earlyUpdate = 91_000_001;
        SnakeMotion turn = first.updated(List.of(new Point(10, 10), new Point(10, 9)), earlyUpdate, false);
        assertEquals(first.headPosition(first.progress(earlyUpdate)), turn.headPosition(0));
    }

    @Test
    void boostedAnimationUsesTheSameIntervalAsTheArenaClock() {
        SnakeMotion before = SnakeMotion.settled(List.of(new Point(8, 10), new Point(9, 10)));
        SnakeMotion moved = before.updated(List.of(new Point(9, 10), new Point(10, 10)), 1, true);
        assertEquals(Arena.moveIntervalMillis(true) * 1_000_000L, moved.durationNanos());
        assertEquals(new Point2D(10, 10), moved.headPosition(moved.progress(80_000_001)));
    }

    @Test
    void scoutArrowPointsTowardARivalFromTheCurrentPlayerHead() {
        Point2D player = new Point2D(50, 80);
        Point2D toRival = new Point2D(-3, 4).normalize();
        Point2D arrow = ArenaView.scoutArrowAnchor(player, toRival, List.of());
        assertEquals(toRival.getX(), arrow.subtract(player).normalize().getX(), 1e-9);
        assertEquals(toRival.getY(), arrow.subtract(player).normalize().getY(), 1e-9);

        Point2D shiftedPlayer = player.add(12.5, -8);
        Point2D shiftedArrow = ArenaView.scoutArrowAnchor(shiftedPlayer, toRival, List.of());
        assertEquals(12.5, shiftedArrow.getX() - arrow.getX(), 1e-9);
        assertEquals(-8, shiftedArrow.getY() - arrow.getY(), 1e-9);
    }

    @Test
    void scoutArrowsKeepTheirBearingWhenSeveralRivalsAreInTheSameDirection() {
        Point2D center = new Point2D(20, 20);
        Point2D east = new Point2D(1, 0);
        Point2D first = ArenaView.scoutArrowAnchor(center, east, List.of());
        Point2D second = ArenaView.scoutArrowAnchor(center, east, List.of(first));
        Point2D third = ArenaView.scoutArrowAnchor(center, east, List.of(first, second));
        assertEquals(20, second.getY());
        assertEquals(20, third.getY());
        assertEquals(first.distance(second), second.distance(third), 1e-9);
        assertEquals(32, second.distance(third), 1e-9);
    }
}
