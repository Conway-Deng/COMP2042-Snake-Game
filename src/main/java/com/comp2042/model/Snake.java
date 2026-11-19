package com.comp2042.model;

import java.awt.*;
import java.util.ArrayList;

public class Snake {
    private boolean dead = false;
    private final Point head = new Point();
    private final ArrayList<Point> body = new ArrayList<>();
    private final int gx;
    private final int gy;
    private boolean ignoreBorders = false;
    private boolean noBorder;
    private Obstacle obstacle;
    private int snakeDir = 270;

    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /** Moves the head one cell. The game then calls ateCoin to finish the tail update. */
    public void move(char dir) {
        if (dead) {
            return;
        }
        Point next = new Point(head);
        switch (dir) {
            case 'U' -> { snakeDir = 0; next.translate(0, -1); }
            case 'D' -> { snakeDir = 180; next.translate(0, 1); }
            case 'L' -> { snakeDir = 270; next.translate(-1, 0); }
            case 'R' -> { snakeDir = 90; next.translate(1, 0); }
            default -> throw new IllegalArgumentException("Unknown direction");
        }
        if (outsideBoard(next)) {
            if (!ignoreBorders && !noBorder) {
                dead = true;
                return;
            }
            next.setLocation(Math.floorMod(next.x, gx), Math.floorMod(next.y, gy));
        }
        if (obstacle.contains(next) || hitsBody(next)) {
            dead = true;
            return;
        }
        body.add(new Point(head));
        head.setLocation(next);
    }

    private boolean hitsBody(Point next) {
        // The old tail leaves this cell during a normal move.
        for (int i = 1; i < body.size(); i++) {
            if (body.get(i).equals(next)) {
                return true;
            }
        }
        return false;
    }

    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    private boolean outsideBoard(Point cell) {
        return cell.x < 0 || cell.y < 0 || cell.x >= gx || cell.y >= gy;
    }

    public boolean hitSelf() {
        return body.contains(head);
    }

    public ArrayList<Point> getBody() {
        ArrayList<Point> copy = new ArrayList<>();
        for (Point cell : body) {
            copy.add(new Point(cell));
        }
        return copy;
    }

    public Point getHead() {
        return new Point(head);
    }

    public boolean getDead() {
        return dead;
    }

    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    public int getSnakeDir() {
        return snakeDir;
    }

}
