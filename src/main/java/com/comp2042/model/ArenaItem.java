package com.comp2042.model;

/** Special pickups that can appear on the open field. */
public enum ArenaItem {
    /** Adds two segments to the collecting snake. */
    DIAMOND,
    /** Activates one timed collision guard on pickup. */
    HELMET,
    /** Temporarily shortens the time between single-cell moves. */
    BOOTS,
    /** Reveals off-screen rivals for a short time. */
    SCOUT_STONE
}
