package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Tracks one board position and a respawn delay for each special pickup. */
final class ArenaItems {
    private static final int RESPAWN_TICKS = 24;
    private final Map<ArenaItem, Point> cells = new EnumMap<>(ArenaItem.class);
    private final Map<ArenaItem, Integer> waits = new EnumMap<>(ArenaItem.class);

    /**
     * Places a pickup using a copy of its coordinate.
     * @param item pickup type to place
     * @param cell position selected by the arena
     */
    void place(ArenaItem item, Point cell) {
        cells.put(item, new Point(cell));
    }

    /**
     * Looks up a pickup without exposing its stored position.
     * @param item pickup type to find
     * @return a copy of the cell, or null if the pickup is absent
     */
    Point position(ArenaItem item) {
        Point position = cells.get(item);
        return position == null ? null : new Point(position);
    }

    /**
     * Looks up a pickup at a board cell.
     * @param cell cell being checked
     * @return pickup found there, or null if no pickup occupies the cell
     */
    ArenaItem at(Point cell) {
        for (var entry : cells.entrySet()) {
            if (entry.getValue().equals(cell)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Removes the pickup at a cell and starts its respawn delay.
     * @param cell cell entered by a snake
     * @return collected pickup, or null if the cell was empty
     */
    ArenaItem take(Point cell) {
        ArenaItem item = at(cell);
        if (item != null) {
            cells.remove(item);
            waits.put(item, RESPAWN_TICKS);
        }
        return item;
    }

    /**
     * Updates respawn delays and finds absent pickups ready to return.
     * @return pickup types eligible to spawn this turn
     */
    List<ArenaItem> readyToSpawn() {
        List<ArenaItem> ready = new ArrayList<>();
        for (ArenaItem item : ArenaItem.values()) {
            if (cells.containsKey(item)) {
                continue;
            }
            int wait = waits.getOrDefault(item, 0);
            if (wait > 0) {
                waits.put(item, wait - 1);
            } else {
                ready.add(item);
            }
        }
        return ready;
    }
}
