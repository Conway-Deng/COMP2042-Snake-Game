package com.comp2042.model;

/** Tracks the holder and remaining turns of one Arena pickup. */
final class PickupEffect {
    private int owner = -1;
    private int turnsRemaining;

    /**
     * Starts the effect for the snake that collected the pickup.
     * @param snake participant index, with zero for the player
     * @param turns positive number of turns to store
     */
    void activate(int snake, int turns) {
        owner = snake;
        turnsRemaining = turns;
    }

    /**
     * Reads the current holder.
     * @return participant index, or -1 while inactive
     */
    int owner() {
        return owner;
    }

    /**
     * Checks whether a snake has this effect.
     * @param snake participant index
     * @return whether this participant is the current holder
     */
    boolean heldBy(int snake) {
        return snake >= 0 && owner == snake;
    }

    /**
     * Uses one turn of the effect and clears it when the time runs out.
     * @return the former owner's index on expiry, or -1 otherwise
     */
    int endTurn() {
        if (owner == -1 || --turnsRemaining > 0) {
            return -1;
        }
        int expiredOwner = owner;
        clear();
        return expiredOwner;
    }

    /** Clears the holder and resets the duration. */
    void clear() {
        owner = -1;
        turnsRemaining = 0;
    }

    /**
     * Clears the effect if it belongs to an eliminated snake.
     * @param snake eliminated participant
     * @return whether this effect was cleared
     */
    boolean clearFor(int snake) {
        if (heldBy(snake)) {
            clear();
            return true;
        }
        return false;
    }
}
