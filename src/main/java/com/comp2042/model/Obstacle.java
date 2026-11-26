package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Random;

public class Obstacle {
    private final ArrayList<Point> obstacles = new ArrayList<>();
    private final int width;
    private final int height;

    public Obstacle(int x, int y) {
        width = x;
        height = y;
    }

    /** Places up to the requested number of obstacles in distinct unoccupied cells. */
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

    void add(Point cell) {
        if (cell.x < 0 || cell.x >= width || cell.y < 0 || cell.y >= height) {
            throw new IllegalArgumentException("Obstacle is outside the board: " + cell);
        }
        if (!contains(cell)) {
            obstacles.add(new Point(cell));
        }
    }

    void remove(Point cell) {
        obstacles.remove(cell);
    }

    public boolean contains(Point cell) {
        return obstacles.contains(cell);
    }

    public int size() {
        return obstacles.size();
    }

    public ArrayList<Point> getObstacles() {
        ArrayList<Point> copy = new ArrayList<>();
        for (Point cell : obstacles) {
            copy.add(new Point(cell));
        }
        return copy;
    }

    public void reset() {
        obstacles.clear();
    }
}
