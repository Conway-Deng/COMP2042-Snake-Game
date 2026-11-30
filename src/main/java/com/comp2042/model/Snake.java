package com.comp2042.model;

import java.awt.*;
import java.util.ArrayList;

/** Updates the snake positions and checks collisions on the board. */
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

    /**
     * Places a two-cell snake at the centre of the board, facing left.
     * @param x board width in cells
     * @param y board height in cells
     * @param noBorder whether the snake can wrap at the board edges by default
     * @param obstacle the obstacle positions used for collision checks
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /**
     * Moves one cell and checks for collisions. After a successful move, call ateCoin to update the tail.
     * @param dir U, D, L or R for up, down, left or right
     * @throws IllegalArgumentException if the direction is unknown
     */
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

    /**
     * Checks the destination against the body except for the tail cell that can be vacated.
     * @param next the proposed head position
     * @return true if a body segment other than the tail occupies the destination
     */
    private boolean hitsBody(Point next) {
        // The old tail leaves this cell during a normal move.
        for (int i = 1; i < body.size(); i++) {
            if (body.get(i).equals(next)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Uses neighbouring cells to orient a straight body sprite.
     * @param bodyCount body segment index counted from the tail
     * @return rotation in degrees
     */
    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    /**
     * Checks for a coin at the head after a move. Removes the old tail when the snake has not eaten, keeping its length the same.
     * @param coin the current coin on the board
     * @return true if the snake collected the coin
     */
    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    /**
     * Checks a position against the board dimensions.
     * @param cell the position to check
     * @return true if either coordinate is outside the board
     */
    private boolean outsideBoard(Point cell) {
        return cell.x < 0 || cell.y < 0 || cell.x >= gx || cell.y >= gy;
    }

    /**
     * Checks whether the head overlaps a stored body cell.
     * @return true if the body contains the current head position
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Provides the body positions without exposing the snake's mutable points.
     * @return a copy of the body positions, ordered from the tail towards the head
     */
    public ArrayList<Point> getBody() {
        ArrayList<Point> copy = new ArrayList<>();
        for (Point cell : body) {
            copy.add(new Point(cell));
        }
        return copy;
    }

    /**
     * Provides the head position without exposing the stored point.
     * @return a copy of the head coordinates
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Reports whether a collision has ended the run.
     * @return true once the snake has died
     */
    public boolean getDead() {
        return dead;
    }

    /**
     * Enables or clears the temporary border-crossing bonus.
     * @param ign whether to allow wrapping in addition to the difficulty setting
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /**
     * Provides the heading for drawing the head sprite.
     * @return rotation in degrees
     */
    public int getSnakeDir() {
        return snakeDir;
    }

}
