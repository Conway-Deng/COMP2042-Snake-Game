package com.comp2042.model;

/** Represents the coin that lets the snake cross the board edges. */
public class BlueCoin extends Coin {

    /**
     * Places a blue coin in a free cell.
     * @param x board width in cells
     * @param y board height in cells
     * @param snek the snake whose occupied cells are excluded
     * @param obstacle the blocked cells excluded from placement
     */
    public BlueCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Provides the score reward for collecting a blue coin.
     * @return 5 points
     */
    public int getPoints() {
        int points = 5;
        return points;
    }

    /**
     * Identifies the blue coin sprite.
     * @return the sprite path relative to the classpath
     */
    @Override
    public String getImagePath() {
        return "resources/views/res/bluecoin.png";
    }
}
