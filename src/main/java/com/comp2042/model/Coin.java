package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Random;

/** Represents a collectable coin placed in an unoccupied cell. */
public class Coin {
    private final Point pos;

    /**
     * Places a regular coin at a randomly selected free cell.
     * @param x board width in cells
     * @param y board height in cells
     * @param snek the snake whose occupied cells are excluded
     * @param obstacle the blocked cells excluded from placement
     * @throws IllegalStateException if no free cell is available
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        ArrayList<Point> available = new ArrayList<>();
        Point head = snek.getHead();
        ArrayList<Point> body = snek.getBody();
        for (int row = 0; row < y; row++) {
            for (int column = 0; column < x; column++) {
                Point cell = new Point(column, row);
                if (!cell.equals(head) && !body.contains(cell) && !obstacle.contains(cell)) {
                    available.add(cell);
                }
            }
        }
        if (available.isEmpty()) {
            throw new IllegalStateException("No free cell for a coin");
        }
        pos = available.get(new Random().nextInt(available.size()));
    }

    /**
     * Provides the coin position without exposing the stored point.
     * @return a copy of the coin coordinates
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * Provides the score reward for collecting this coin.
     * @return the points to add to the displayed score
     */
    public int getPoints() {
        int points = 5;
        return points;
    }

    /**
     * Identifies the sprite the view should load.
     * @return the sprite path relative to the classpath
     */
    public String getImagePath() {
        return "resources/views/res/redcoin.png";
    }
}
