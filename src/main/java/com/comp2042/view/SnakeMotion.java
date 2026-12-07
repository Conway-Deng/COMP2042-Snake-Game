package com.comp2042.view;

import com.comp2042.model.Arena;
import java.awt.Point;
import java.util.List;
import javafx.geometry.Point2D;

/**
 * Moves the complete Arena sprite pose between committed positions.
 * @param cells committed positions ordered from tail to head
 * @param startHead head position where the transition starts
 * @param startedAt transition start time in nanoseconds
 * @param durationNanos transition duration, or zero when settled
 */
record SnakeMotion(List<Point> cells, Point2D startHead, long startedAt, long durationNanos) {
    /**
     * Displays the current positions without a transition.
     * @param cells positions from tail to head
     * @return settled drawing state
     */
    static SnakeMotion settled(List<Point> cells) {
        Point2D head = cells.isEmpty() ? Point2D.ZERO : headOf(cells);
        return new SnakeMotion(cells, head, 0, 0);
    }

    /**
     * Starts the next move from the head position already drawn on screen.
     * @param nextCells latest committed positions from tail to head
     * @param now current time in nanoseconds
     * @param boosted whether speed boots are active
     * @return drawing state for the latest positions
     */
    SnakeMotion updated(List<Point> nextCells, long now, boolean boosted) {
        if (nextCells.isEmpty() || cells.isEmpty()) {
            return settled(nextCells);
        }
        if (nextCells.equals(cells)) {
            return this;
        }
        if (nextCells.getLast().equals(cells.getLast())) {
            return new SnakeMotion(nextCells, startHead, startedAt, durationNanos);
        }
        long duration = Arena.moveIntervalMillis(boosted) * 1_000_000L;
        return new SnakeMotion(nextCells, headPosition(progress(now)), now, duration);
    }

    /**
     * Measures how far this transition has progressed.
     * @param now current time in nanoseconds
     * @return zero at the start of a move and one when it has finished
     */
    double progress(long now) {
        return durationNanos == 0 ? 1 : Math.clamp((double) (now - startedAt) / durationNanos, 0.0, 1.0);
    }

    /**
     * Locates the head between moves for both the camera and the sprite.
     * @param fraction elapsed portion of the transition
     * @return drawing position of the head in grid coordinates
     */
    Point2D headPosition(double fraction) {
        Point2D target = headOf(cells);
        return startHead.add(target.subtract(startHead).multiply(fraction));
    }

    /**
     * Finds the offset to apply to all sprites in this pose.
     * @param fraction elapsed portion of the transition
     * @return shared grid offset from the committed cells
     */
    Point2D offset(double fraction) {
        return headPosition(fraction).subtract(headOf(cells));
    }

    /**
     * Finds the committed head coordinates.
     * @param cells living snake's cells from tail to head
     * @return coordinates of the last cell
     */
    private static Point2D headOf(List<Point> cells) {
        Point head = cells.getLast();
        return new Point2D(head.x, head.y);
    }
}
