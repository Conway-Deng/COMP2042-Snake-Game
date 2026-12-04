package com.comp2042.controller;

import com.comp2042.model.Coin;
import com.comp2042.model.CoinFactory;
import com.comp2042.model.Game;
import com.comp2042.model.Level;
import com.comp2042.view.GameView;
import com.comp2042.view.GameAudio;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.Point;
import java.util.List;
import java.util.Random;

/** Handles keyboard input and advances the game on each JavaFX tick. */
public class GameController {
    private Snake snek;
    private Coin coin;
    private final CoinFactory coinFactory = new CoinFactory();
    private final GameView gameView;
    private final GameAudio audio;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;
    private final List<Level> levels;
    private int levelIndex;

    private KeyCode key = KeyCode.LEFT;
    private KeyCode lastMove = KeyCode.LEFT;

    /**
     * Starts the timer controls and prepares the first round.
     * @param game score and board settings
     * @param gameView board and status display
     * @param stage game window
     * @param levels challenge maps in order, or an empty list for classic play
     * @param audio coin pickup sound
     */
    public GameController(Game game, GameView gameView, Stage stage, List<Level> levels, GameAudio audio) {
        this.audio = audio;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.levels = List.copyOf(levels);
        this.obstacle = new Obstacle(game.getWidth(), game.getHeight());
        stage.setOnHidden(event -> animation.stop());
        animation.setCycleCount(Animation.INDEFINITE);
        reset();
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));

    /**
     * Advances the snake once, handles coin collection, refreshes the display and stops the timer when the run ends.
     */
    private void tick() {
        if (snek.getDead() || game.gameWon()) {
            animation.stop();
            return;
        }
        Point previous = snek.getHead();
        switch (key) {
            case LEFT -> snek.move('L');
            case RIGHT -> snek.move('R');
            case UP -> snek.move('U');
            case DOWN -> snek.move('D');
            default -> throw new IllegalStateException("Expected an arrow key");
        }
        if (!snek.getDead() && !levels.isEmpty()) {
            game.recordShortcutMove(levels.get(levelIndex), previous, snek.getHead());
        }
        if (!snek.getDead() && snek.ateCoin(coin)) {
            audio.playCoin();
            applyCoinReward();
            game.incScore();
            if (!levels.isEmpty()) {
                levels.get(levelIndex).openGateIfReady(obstacle, game.getCoinsCollected());
            }
            if (!game.gameWon()) {
                newCoin();
            }
        }
        lastMove = key;
        gameView.drawGrid(coin, snek, obstacle);
        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();
        if (snek.getDead() || game.gameWon()) {
            animation.stop();
        }
    }

    /**
     * Handles steering, pause, restart, level advancement, display size and menu return.
     * @param event key press in the game scene
     */
    public void handle(KeyEvent event) {
        KeyCode requested = event.getCode();
        if (requested.isArrowKey()) {
            KeyCode next = directionAfterPress(lastMove, key, requested);
            if (snek.getDead() || game.gameWon() || next == null) {
                return;
            }
            if (next != key) {
                KeyCode previous = key;
                key = next;
                gameView.turnDir(snek, previous, key);
            }
            if (animation.getStatus() != Animation.Status.RUNNING) {
                gameView.showPlaying();
                animation.play();
            }
            return;
        }

        if (requested == KeyCode.P && animation.getStatus() == Animation.Status.RUNNING) {
            animation.pause();
            gameView.showPaused();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
        }

        if (event.getCode().equals(KeyCode.ENTER) && game.gameWon() && levelIndex + 1 < levels.size()) {
            levelIndex++;
            reset();
        }

        if (requested == KeyCode.PLUS || requested == KeyCode.ADD || (requested == KeyCode.EQUALS && event.isShiftDown())) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coin);
        }

        if (requested == KeyCode.MINUS || requested == KeyCode.SUBTRACT) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coin);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            stage.close();
        }
    }

    /**
     * Checks whether an arrow key can be accepted without reversing the snake.
     * @param current the direction already selected
     * @param requested the key the player pressed
     * @return true if the request is an arrow key and does not reverse the current direction
     */
    static boolean isValidTurn(KeyCode current, KeyCode requested) {
        return switch (current) {
            case LEFT -> requested.isArrowKey() && requested != KeyCode.RIGHT;
            case RIGHT -> requested.isArrowKey() && requested != KeyCode.LEFT;
            case UP -> requested.isArrowKey() && requested != KeyCode.DOWN;
            case DOWN -> requested.isArrowKey() && requested != KeyCode.UP;
            default -> false;
        };
    }

    /**
     * Selects at most one turn between moves. Repeating the heading leaves that turn available.
     * @param lastMove direction used on the most recent move
     * @param selected direction already chosen for the next move
     * @param requested key pressed by the player
     * @return the next direction, or null for input that must not start or resume play
     */
    static KeyCode directionAfterPress(KeyCode lastMove, KeyCode selected, KeyCode requested) {
        if (!isValidTurn(selected, requested)) {
            return null;
        }
        if (selected != lastMove) {
            return selected;
        }
        return requested;
    }

    /** Rebuilds the current round, placing fixed walls before the snake and first coin. */
    private void reset() {
        animation.stop();
        obstacle.reset();
        gameView.clearTurns();

        if (levels.isEmpty()) {
            game.resetScore();
        } else {
            Level level = levels.get(levelIndex);
            game.resetScore(level.getCoinTarget());
            level.placeWalls(obstacle);
            gameView.showLevel(level, levelIndex + 1, levels.size());
        }

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        animation.setRate(game.getSpeed());
        key = KeyCode.LEFT;
        lastMove = key;

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        gameView.showReady();
        gameView.drawGrid(coin, snek, obstacle);
    }

    /**
     * Clears temporary movement effects, applies the collected coin's effect and awards its points.
     */
    private void applyCoinReward() {
        animation.setRate(game.getSpeed() + coin.getSpeedBonus());
        snek.ignoreBorders(coin.allowsBorderCrossing());
        if (coin.addsObstacles()) {
            int previousCount = obstacle.size();
            int range = Math.max(1, game.getWidth() * game.getHeight() / 20);
            obstacle.newObstacles(snek, coin, 3 + new Random().nextInt(range));
            game.decMaxScore(obstacle.size() - previousCount);
        }
        game.addPoints(coin.getPoints());
    }

    /** Asks the factory to place the next coin after a collection. */
    private void newCoin() {
        coin = coinFactory.create(game, snek, obstacle);
    }
}
