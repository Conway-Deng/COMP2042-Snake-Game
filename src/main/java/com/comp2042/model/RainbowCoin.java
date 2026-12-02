package com.comp2042.model;

/** Represents the coin that temporarily increases movement speed. */
public class RainbowCoin extends Coin {

    /**
     * Places a rainbow coin in a free cell.
     * @param x board width in cells
     * @param y board height in cells
     * @param snek the snake whose occupied cells are excluded
     * @param obstacle the blocked cells excluded from placement
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Provides the temporary movement boost.
     * @return the amount added to the base movement rate
     */
    @Override
    public double getSpeedBonus() {
        return 5;
    }

    /**
     * Identifies the rainbow coin sprite.
     * @return the sprite path relative to the classpath
     */
    @Override
    public String getImagePath() {
        return "resources/views/res/rainbowcoin.png";
    }
}
