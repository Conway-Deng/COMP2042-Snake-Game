package com.comp2042.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.geometry.Point2D;

import java.awt.Point;
import java.util.List;

/** Loads and draws the original snake sprites for both game modes. */
final class SnakeSprites {
    static final Color BOARD_COLOR = Color.web("#feffe4");
    final Image head = new Image("resources/views/res/snakehead.png");
    final Image body = new Image("resources/views/res/snakebody.png");
    final Image turn = new Image("resources/views/res/snaketurnleft.png");
    final Image tail = new Image("resources/views/res/snaketail.png");

    /**
     * Draws a snake whose cells run from tail to head.
     * @param gc drawing surface
     * @param motion current snake positions and their drawing transition
     * @param fraction elapsed portion of the transition
     * @param size width of one cell
     */
    void drawArenaSnake(GraphicsContext gc, SnakeMotion motion, double fraction, double size) {
        List<Point> cells = motion.to();
        int first = 0;
        // Fresh growth can stack multiple segments on the same tail cell.
        while (first + 1 < cells.size() && cells.get(first).equals(cells.get(first + 1))) {
            first++;
        }
        int last = cells.size() - 1;
        for (int i = first; i < last; i++) {
            Point cell = cells.get(i);
            Point next = cells.get(i + 1);
            Point2D position = motion.position(i, fraction);
            if (i == first) {
                draw(gc, tail, position.getX(), position.getY(), heading(cell, next), size);
                continue;
            }
            Point previous = cells.get(i - 1);
            if (previous.x == next.x || previous.y == next.y) {
                draw(gc, body, position.getX(), position.getY(), previous.x == next.x ? 0 : 270, size);
            } else {
                draw(gc, turn, position.getX(), position.getY(), cornerAngle(previous, cell, next), size);
            }
        }
        int angle = first == last ? 0 : heading(cells.get(last - 1), cells.getLast());
        Point2D position = motion.position(last, fraction);
        draw(gc, head, position.getX(), position.getY(), angle, size);
    }

    /**
     * Finds the orientation of the original turn sprite.
     * @param previous cell on the tail side of the corner
     * @param corner corner cell
     * @param next cell on the head side of the corner
     * @return clockwise rotation in degrees
     */
    static int cornerAngle(Point previous, Point corner, Point next) {
        boolean connectsRight = previous.x > corner.x || next.x > corner.x;
        boolean connectsUp = previous.y < corner.y || next.y < corner.y;
        if (connectsRight) {
            return connectsUp ? 180 : 270;
        }
        return connectsUp ? 90 : 0;
    }

    /**
     * Finds the direction between consecutive cells.
     * @param from the earlier cell
     * @param to the later cell
     * @return clockwise rotation in degrees, with zero pointing up
     */
    private static int heading(Point from, Point to) {
        if (to.x != from.x) {
            return to.x > from.x ? 90 : 270;
        }
        return to.y > from.y ? 180 : 0;
    }

    /**
     * Draws a sprite rotated around the middle of its cell.
     * @param gc drawing surface
     * @param sprite original image
     * @param cell map position
     * @param angle clockwise rotation in degrees
     * @param size width of one cell
     */
    static void draw(GraphicsContext gc, Image sprite, Point cell, int angle, double size) {
        draw(gc, sprite, cell.x, cell.y, angle, size);
    }

    /**
     * Draws a rotated sprite at a possibly fractional grid position.
     * @param gc drawing surface
     * @param sprite original image
     * @param x horizontal position in cells
     * @param y vertical position in cells
     * @param angle clockwise rotation in degrees
     * @param size width of one cell
     */
    private static void draw(GraphicsContext gc, Image sprite, double x, double y, int angle, double size) {
        gc.save();
        gc.translate((x + 0.5) * size, (y + 0.5) * size);
        gc.rotate(angle);
        gc.drawImage(sprite, -size / 2, -size / 2, size, size);
        gc.restore();
    }
}
