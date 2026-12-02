package com.comp2042.model;

/** Represents the coin that places obstacles on the board. */
public class SilverCoin extends Coin {

    /**
     * Places a silver coin in a free cell.
     * @param x board width in cells
     * @param y board height in cells
     * @param snek the snake whose occupied cells are excluded
     * @param obstacle the blocked cells excluded from placement
     */
    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Requests new walls when a silver coin is collected.
     * @return true for a silver coin
     */
    @Override
    public boolean addsObstacles() {
        return true;
    }

    /**
     * Identifies the silver coin sprite.
     * @return the sprite path relative to the classpath
     */
    @Override
    public String getImagePath() {
        return "resources/views/res/silvercoin.png";
    }
}
