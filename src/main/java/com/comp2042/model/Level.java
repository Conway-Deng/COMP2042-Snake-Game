package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/** Defines a fixed challenge map, its collection target, and an optional shortcut. */
public final class Level {
    private final String name;
    private final int coinTarget;
    private final List<Point> walls;
    private final List<Point> gateCells;
    private final int gateTarget;

    private Level(String name, int coinTarget, List<Point> walls, List<Point> gateCells, int gateTarget) {
        this.name = name;
        this.coinTarget = coinTarget;
        this.walls = walls;
        this.gateCells = gateCells;
        this.gateTarget = gateTarget;
    }

    /** Builds the two challenge maps for the 20 by 20 board. */
    public static List<Level> challengeLevels() {
        List<Point> corridors = new ArrayList<>();
        for (int x = 4; x <= 15; x++) {
            corridors.add(new Point(x, 6));
            corridors.add(new Point(x, 14));
        }

        List<Point> divider = new ArrayList<>();
        for (int y = 2; y <= 17; y++) {
            divider.add(new Point(7, y));
        }
        // The gap at each end gives both sides a route before the gate opens.
        List<Point> gate = List.of(new Point(7, 9), new Point(7, 10));

        return List.of(
                new Level("Corridors", 5, corridors, List.of(), 0),
                new Level("Shortcut", 7, divider, gate, 3)
        );
    }

    /** Places the level walls on an empty board, including the closed gate. */
    public void placeWalls(Obstacle obstacles) {
        for (Point wall : walls) {
            obstacles.add(wall);
        }
    }

    /** Removes the gate cells once the collection target for the shortcut is met. */
    public void openGateIfReady(Obstacle obstacles, int coinsCollected) {
        if (hasGate() && coinsCollected >= gateTarget) {
            for (Point cell : gateCells) {
                obstacles.remove(cell);
            }
        }
    }

    public String getName() {
        return name;
    }

    public int getCoinTarget() {
        return coinTarget;
    }

    public boolean hasGate() {
        return !gateCells.isEmpty();
    }

    public boolean isGateCell(Point cell) {
        return gateCells.contains(cell);
    }

    public int getGateTarget() {
        return gateTarget;
    }
}
