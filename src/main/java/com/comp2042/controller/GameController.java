package com.comp2042.controller;

import com.comp2042.model.BlueCoin;
import com.comp2042.model.Coin;
import com.comp2042.model.CoinFactory;
import com.comp2042.model.Game;
import com.comp2042.view.GameView;
import com.comp2042.model.Obstacle;
import com.comp2042.model.RainbowCoin;
import com.comp2042.model.SilverCoin;
import com.comp2042.model.Snake;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

public class GameController {
    private Snake snek;
    private Coin coin;
    private final CoinFactory coinFactory = new CoinFactory();
    private GameView gameView;
    private Game game;
    private Stage stage;
    private Obstacle obstacle;

    private KeyCode key = KeyCode.LEFT;
    private boolean keyPressed = false;

    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;

        this.obstacle = obstacle;
        stage.setOnHidden(event -> animation.stop());
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));

    private void tick() {
        if (snek.getDead() || game.gameWon()) {
            animation.stop();
            return;
        }
        switch (key) {
            case LEFT -> snek.move('L');
            case RIGHT -> snek.move('R');
            case UP -> snek.move('U');
            case DOWN -> snek.move('D');
            default -> throw new IllegalStateException("Expected an arrow key");
        }
        if (!snek.getDead() && snek.ateCoin(coin)) {
            powerCoin();
            game.incScore();
            if (!game.gameWon()) {
                newCoin();
            }
        }
        keyPressed = false;
        gameView.drawGrid(coin, snek, obstacle);
        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();
        if (snek.getDead() || game.gameWon()) {
            animation.stop();
        }
    }

    public void handle(KeyEvent event) {
        if (event.getCode().isArrowKey() && !snek.getDead() && !game.gameWon()) animation.play();

        if (isValidTurn(key, event.getCode()) && !keyPressed && !snek.getDead() && !game.gameWon()) {
            KeyCode lastKey = key;
            key = event.getCode();
            keyPressed = true;
            gameView.turnDir(snek, lastKey, key);
        }

        if (event.getCode().equals(KeyCode.P)) {
            animation.stop();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
        }

        if (event.getCode().equals(KeyCode.PLUS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coin);
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coin);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            MainMenuController mainMenuController = new MainMenuController();
            mainMenuController.getViewManager().getPrimaryStage().show();
            mainMenuController.getViewManager().getGameStage().close();
        }
    }

    static boolean isValidTurn(KeyCode current, KeyCode requested) {
        return switch (current) {
            case LEFT -> requested.isArrowKey() && requested != KeyCode.RIGHT;
            case RIGHT -> requested.isArrowKey() && requested != KeyCode.LEFT;
            case UP -> requested.isArrowKey() && requested != KeyCode.DOWN;
            case DOWN -> requested.isArrowKey() && requested != KeyCode.UP;
            default -> false;
        };
    }

    private void reset() {

        animation.stop();
        obstacle.reset();
        gameView.clearTurns();

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);


        animation.setRate(game.getSpeed());
        key = KeyCode.LEFT;
        keyPressed = false;
        game.resetScore();

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snek, obstacle);
    }

    private void powerCoin() {
        animation.setRate(game.getSpeed());
        snek.ignoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            RainbowCoin tempCoin = (RainbowCoin) coin;
            animation.setRate(game.getSpeed() + tempCoin.getSpeedBonus());
        } else if (coin.getClass().equals(SilverCoin.class)){
            Random rnd = new Random();
            obstacle.newObstacles(snek, coin, rnd.nextInt(game.getWidth() * game.getHeight()/ 20) +3);
            game.decMaxScore(obstacle.size());
        } else if (coin.getClass().equals(BlueCoin.class)) {
            snek.ignoreBorders(true);
        }
        game.addPoints(coin.getPoints());
    }

    private void newCoin() {
        coin = coinFactory.create(game, snek, obstacle);
    }
}
