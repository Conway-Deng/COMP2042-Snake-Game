package com.comp2042.model;

/** Represents the coin with a larger points reward. */
public class GoldCoin extends Coin {

    /**
     * Places a gold coin in a free cell.
     * @param x board width in cells
     * @param y board height in cells
     * @param snek the snake whose occupied cells are excluded
     * @param obstacle the blocked cells excluded from placement
     */
    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /**
     * Identifies the gold coin sprite.
     * @return the sprite path relative to the classpath
     */
    @Override
    public String getImagePath() {
        return "resources/views/res/goldcoin.png";
    }

    /**
     * Provides the score reward for collecting a gold coin.
     * @return 15 points
     */
    public int getPoints() {
        int points = 15;
        return points;
    }
}
