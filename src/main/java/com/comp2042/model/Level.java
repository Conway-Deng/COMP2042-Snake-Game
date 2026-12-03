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

    /**
     * Defines one fixed challenge map.
     * @param name title shown above the board
     * @param coinTarget pickups needed to finish
     * @param walls initial blocked cells
     * @param gateCells walls removed when the shortcut opens
     * @param gateTarget pickups required to open the shortcut
     */
    private Level(String name, int coinTarget, List<Point> walls, List<Point> gateCells, int gateTarget) {
        this.name = name;
        this.coinTarget = coinTarget;
        this.walls = walls;
        this.gateCells = gateCells;
        this.gateTarget = gateTarget;
    }

    /**
     * Builds the two maps for the twenty-cell-square challenge board.
     * @return corridor and shortcut levels in play order
     */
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

    /**
     * Places the initial blocked cells, including a closed shortcut.
     * @param obstacles empty board for this round
     */
    public void placeWalls(Obstacle obstacles) {
        for (Point wall : walls) {
            obstacles.add(wall);
        }
    }

    /**
     * Removes the shortcut walls when enough coins have been collected.
     * @param obstacles live blocked cells
     * @param coinsCollected pickup count for this round
     */
    public void openGateIfReady(Obstacle obstacles, int coinsCollected) {
        if (hasGate() && coinsCollected >= gateTarget) {
            for (Point cell : gateCells) {
                obstacles.remove(cell);
            }
        }
    }

    /**
     * Reads the map title.
     * @return level name
     */
    public String getName() {
        return name;
    }

    /**
     * Reads the collection goal.
     * @return coins needed to finish
     */
    public int getCoinTarget() {
        return coinTarget;
    }

    /**
     * Checks whether the map contains a shortcut.
     * @return true if the map defines gate cells
     */
    public boolean hasGate() {
        return !gateCells.isEmpty();
    }

    /**
     * Checks whether a cell belongs to the map’s gate.
     * @param cell board position to check
     * @return true if the position is a gate cell in the original map
     */
    public boolean isGateCell(Point cell) {
        return gateCells.contains(cell);
    }

    /**
     * Supplies the cells to mark on the board after the gate opens.
     * @return independent copies of the gate cells
     */
    public List<Point> getGateCells() {
        List<Point> cells = new ArrayList<>();
        for (Point cell : gateCells) {
            cells.add(new Point(cell));
        }
        return cells;
    }

    /**
     * Reads the shortcut threshold.
     * @return number of coins required to open the gate, or zero for a map without a gate
     */
    public int getGateTarget() {
        return gateTarget;
    }
}
