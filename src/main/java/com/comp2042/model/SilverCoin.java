package com.comp2042.model;

public class SilverCoin extends Coin {

    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    @Override
    public String getImagePath() {
        return "resources/views/res/silvercoin.png";
    }

    public int getPoints() {
        int points = 5;
        return points;
    }
}
