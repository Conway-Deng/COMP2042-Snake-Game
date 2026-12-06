package com.comp2042.model;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;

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
        this(x, y, noBorder, obstacle, new Point(x / 2, y / 2), 'L');
    }

    /**
     * Places the snake at a supplied starting head and direction.
     * @param x board width
     * @param y board height
     * @param noBorder whether the snake may cross the border
     * @param obstacle obstacles on this board
     * @param start starting head cell
     * @param heading initial direction
     */
    Snake(int x, int y, boolean noBorder, Obstacle obstacle, Point start, char heading) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(start);
        this.body.add(nextCell(start, opposite(heading)));
        this.gx = x;
        this.gy = y;
        this.snakeDir = angle(heading);
    }

    /**
     * Finds the adjacent cell in a direction before applying border or collision rules.
     * @param from current cell
     * @param direction direction of movement
     * @return the adjacent cell in that direction
     */
    static Point nextCell(Point from, char direction) {
        return switch (direction) {
            case 'U' -> new Point(from.x, from.y - 1);
            case 'D' -> new Point(from.x, from.y + 1);
            case 'L' -> new Point(from.x - 1, from.y);
            case 'R' -> new Point(from.x + 1, from.y);
            default -> throw new IllegalArgumentException("Unknown direction");
        };
    }

    /**
     * Finds the direction that would reverse a move.
     * @param direction current direction
     * @return the direction facing back along the move
     */
    static char opposite(char direction) {
        return switch (direction) {
            case 'U' -> 'D';
            case 'D' -> 'U';
            case 'L' -> 'R';
            case 'R' -> 'L';
            default -> throw new IllegalArgumentException("Unknown direction");
        };
    }

    /**
     * Converts a direction into a clockwise rotation measured from up.
     * @param direction direction to convert
     * @return rotation in degrees
     */
    private static int angle(char direction) {
        return switch (direction) {
            case 'U' -> 0;
            case 'D' -> 180;
            case 'L' -> 270;
            case 'R' -> 90;
            default -> throw new IllegalArgumentException("Unknown direction");
        };
    }

    /**
     * Checks the head and body for a given cell.
     * @param cell cell to check
     * @return whether the snake occupies the cell
     */
    boolean occupies(Point cell) {
        return head.equals(cell) || body.contains(cell);
    }

    /**
     * Adds segments at the tail, where they unfold during later movement.
     * @param segments number of segments to add
     */
    void growBy(int segments) {
        if (segments > 0) {
            body.addAll(0, Collections.nCopies(segments, new Point(body.getFirst())));
        }
    }

    /**
     * Checks whether a cell holds just the last tail segment.
     * @param cell cell to check
     * @return whether that tail cell can be vacated by advancing one segment
     */
    boolean isTail(Point cell) {
        return body.getFirst().equals(cell) && (body.size() == 1 || !body.get(1).equals(cell));
    }

    /**
     * Moves one cell and checks for collisions. After a successful move, Classic calls
     * {@link #ateCoin(Coin)} and Arena calls {@link #finishMove(boolean)} to update the tail.
     * @param dir U, D, L or R for up, down, left or right
     * @throws IllegalArgumentException if the direction is unknown
     */
    public void move(char dir) {
        if (dead) {
            return;
        }
        Point next = nextCell(head, dir);
        snakeDir = angle(dir);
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
        boolean collected = coin != null && head.equals(coin.getPos());
        finishMove(collected);
        return collected;
    }

    /**
     * Updates the tail after a successful move.
     * @param grows whether the move collected food
     */
    public void finishMove(boolean grows) {
        if (!grows) {
            body.remove(0);
        }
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
     * Counts the whole snake.
     * @return number of segments including the head
     */
    int length() {
        return body.size() + 1;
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
