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

    void place(ArenaItem item, Point cell) {
        cells.put(item, new Point(cell));
    }

    Point position(ArenaItem item) {
        Point position = cells.get(item);
        return position == null ? null : new Point(position);
    }

    ArenaItem at(Point cell) {
        for (var entry : cells.entrySet()) {
            if (entry.getValue().equals(cell)) {
                return entry.getKey();
            }
        }
        return null;
    }

    ArenaItem take(Point cell) {
        ArenaItem item = at(cell);
        if (item != null) {
            cells.remove(item);
            waits.put(item, RESPAWN_TICKS);
        }
        return item;
    }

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
