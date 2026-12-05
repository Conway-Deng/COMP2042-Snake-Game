package com.comp2042.model;

import java.awt.Point;

/** Fixed layouts available for a five-snake match. */
public enum ArenaMap {
    /** An open space for practising turns and body blocks. */
    OPEN_FIELD("Open Field"),
    /** Four islands leave gaps for interceptions and escapes. */
    FOUR_ISLANDS("Four Islands");

    private final String label;

    ArenaMap(String label) {
        this.label = label;
    }

    void placeWalls(Obstacle walls) {
        if (this == FOUR_ISLANDS) {
            for (int top : new int[]{11, 25}) {
                for (int left : new int[]{12, 26}) {
                    for (int y = top; y < top + 3; y++) {
                        for (int x = left; x < left + 2; x++) {
                            walls.add(new Point(x, y));
                        }
                    }
                }
            }
        }
    }

    /** @return the name shown in the map selector */
    @Override
    public String toString() {
        return label;
    }
}
