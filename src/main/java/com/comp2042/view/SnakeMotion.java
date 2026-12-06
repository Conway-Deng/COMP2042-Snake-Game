package com.comp2042.view;

import java.awt.Point;
import java.util.List;
import javafx.geometry.Point2D;

/** Positions used to paint a short transition between two committed Arena moves. */
record SnakeMotion(List<Point> from, List<Point> to, long startedAt, long durationNanos) {
    private static final long NORMAL_NANOS = 110_000_000;
    private static final long FAST_NANOS = 70_000_000;

    /**
     * Displays a snake at its committed positions immediately.
     * @param cells positions from tail to head
     * @return settled drawing state
     */
    static SnakeMotion settled(List<Point> cells) {
        return new SnakeMotion(cells, cells, 0, NORMAL_NANOS);
    }

    /**
     * Updates the drawing state after the rules have processed a move or a pickup.
     * @param cells latest committed positions from tail to head
     * @param now current time in nanoseconds
     * @param boosted whether speed boots are active
     * @return transition to the new positions, or an empty drawing state for an eliminated snake
     */
    SnakeMotion updated(List<Point> cells, long now, boolean boosted) {
        if (cells.isEmpty() || to.isEmpty()) {
            return settled(cells);
        }
        if (cells.equals(to)) {
            return this;
        }
        if (cells.getLast().equals(to.getLast())) {
            return new SnakeMotion(from, cells, startedAt, durationNanos);
        }
        return new SnakeMotion(to, cells, now, boosted ? FAST_NANOS : NORMAL_NANOS);
    }

    /**
     * Measures how far this transition has progressed.
     * @param now current time in nanoseconds
     * @return zero at the start of a move and one when it has finished
     */
    double progress(long now) {
        return startedAt == 0 ? 1 : Math.clamp((double) (now - startedAt) / durationNanos, 0.0, 1.0);
    }

    /**
     * Computes a segment's drawing position in grid coordinates.
     * @param segment index from the tail
     * @param fraction elapsed portion of this transition
     * @return a fractional drawing position between the two grid cells
     */
    Point2D position(int segment, double fraction) {
        Point end = to.get(segment);
        Point start = from.get(Math.max(0, segment + from.size() - to.size()));
        return new Point2D(start.x + (end.x - start.x) * fraction, start.y + (end.y - start.y) * fraction);
    }
}
