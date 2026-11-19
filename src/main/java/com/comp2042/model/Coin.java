package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Random;

public class Coin {
    private final Point pos;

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

    public Point getPos() {
        return new Point(pos);
    }

    public int getPoints() {
        int points = 5;
        return points;
    }

    public String getImagePath() {
        return "resources/views/res/redcoin.png";
    }
}
