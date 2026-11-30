package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Random;

/** Stores the blocked cells and chooses positions for new obstacles. */
public class Obstacle {
    private final ArrayList<Point> obstacles = new ArrayList<>();
    private final int width;
    private final int height;

    /**
     * Creates an empty set of blocked cells for a board.
     * @param x board width in cells
     * @param y board height in cells
     */
    public Obstacle(int x, int y) {
        width = x;
        height = y;
    }

    /**
     * Adds obstacles on distinct free cells, up to the space available and a total of 50.
     * @param snake the snake whose head and body cells must stay clear
     * @param coin the coin whose cell must stay clear
     * @param amount maximum number of new obstacles to place
     */
    public void newObstacles(Snake snake, Coin coin, int amount) {
        ArrayList<Point> available = new ArrayList<>();
        Point head = snake.getHead();
        Point coinPosition = coin.getPos();
        ArrayList<Point> body = snake.getBody();
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                Point cell = new Point(column, row);
                if (!cell.equals(coinPosition) && !cell.equals(head)
                        && !body.contains(cell) && !contains(cell)) {
                    available.add(cell);
                }
            }
        }

        Random random = new Random();
        int count = Math.min(amount, Math.min(50 - obstacles.size(), available.size()));
        for (int i = 0; i < count; i++) {
            obstacles.add(available.remove(random.nextInt(available.size())));
        }
    }

    /**
     * Places one fixed wall inside the board, skipping duplicates.
     * @param cell grid coordinates of the wall
     * @throws IllegalArgumentException if the cell is outside the board
     */
    void add(Point cell) {
        if (cell.x < 0 || cell.x >= width || cell.y < 0 || cell.y >= height) {
            throw new IllegalArgumentException("Obstacle is outside the board: " + cell);
        }
        if (!contains(cell)) {
            obstacles.add(new Point(cell));
        }
    }

    /**
     * Opens a blocked cell, if present.
     * @param cell grid coordinates to clear
     */
    void remove(Point cell) {
        obstacles.remove(cell);
    }

    /**
     * Checks whether an obstacle blocks a cell.
     * @param cell the board position to check
     * @return true if an obstacle occupies the cell
     */
    public boolean contains(Point cell) {
        return obstacles.contains(cell);
    }

    /**
     * Counts the obstacle cells.
     * @return the number of blocked cells
     */
    public int size() {
        return obstacles.size();
    }

    /**
     * Provides obstacle positions for drawing without exposing the stored points.
     * @return a copy of all blocked positions
     */
    public ArrayList<Point> getObstacles() {
        ArrayList<Point> copy = new ArrayList<>();
        for (Point cell : obstacles) {
            copy.add(new Point(cell));
        }
        return copy;
    }

    /** Clears all obstacles for a fresh game. */
    public void reset() {
        obstacles.clear();
    }
}
