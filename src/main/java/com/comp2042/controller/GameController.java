package com.comp2042.controller;

import com.comp2042.model.Coin;
import com.comp2042.model.CoinFactory;
import com.comp2042.model.Game;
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
    private final Runnable nextLevel;

    private KeyCode key = KeyCode.LEFT;
    private KeyCode lastMove = KeyCode.LEFT;

    /**
     * Starts the timer controls and prepares the first round.
     * @param game score and board settings
     * @param gameView board and status display
     * @param stage game window
     * @param audio coin pickup sound
     * @param nextLevel action that opens Arena in the current window
     */
    public GameController(Game game, GameView gameView, Stage stage, GameAudio audio, Runnable nextLevel) {
        this.audio = audio;
        this.nextLevel = nextLevel;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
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
        switch (key) {
            case LEFT -> snek.move('L');
            case RIGHT -> snek.move('R');
            case UP -> snek.move('U');
            case DOWN -> snek.move('D');
            default -> throw new IllegalStateException("Expected an arrow key");
        }
        if (!snek.getDead() && snek.ateCoin(coin)) {
            audio.playCoin();
            applyCoinReward();
            game.incScore();
            gameView.updateLevelProgress();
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
     * Handles steering, pause, restart, display size and menu return.
     * @param event key press in the game scene
     */
    public void handle(KeyEvent event) {
        KeyCode requested = steeringKey(event.getCode());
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

        if (requested == KeyCode.PLUS || requested == KeyCode.ADD || (requested == KeyCode.EQUALS && event.isShiftDown())) {
            stage.setFullScreen(true);
        }

        if (requested == KeyCode.MINUS || requested == KeyCode.SUBTRACT) {
            stage.setFullScreen(false);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            stage.close();
        }
    }

    /**
     * Maps letter controls to the same directions as the arrow keys.
     * @param key key pressed by the player
     * @return the equivalent arrow or the original key
     */
    static KeyCode steeringKey(KeyCode key) {
        return switch (key) {
            case W -> KeyCode.UP;
            case A -> KeyCode.LEFT;
            case S -> KeyCode.DOWN;
            case D -> KeyCode.RIGHT;
            default -> key;
        };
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

    /** Rebuilds the classic round with its starting snake and first coin. */
    private void reset() {
        animation.stop();
        obstacle.reset();
        gameView.clearTurns();

        game.resetScore();
        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        animation.setRate(game.getSpeed());
        key = KeyCode.LEFT;
        lastMove = key;

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        gameView.updateLevelProgress();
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

    /** Stops Classic and opens Arena once the training coins are complete. */
    public void openNextLevel() {
        if (game.isArenaUnlocked()) {
            animation.stop();
            nextLevel.run();
        }
    }

    /** Asks the factory to place the next coin after a collection. */
    private void newCoin() {
        coin = coinFactory.createForProgress(game, snek, obstacle);
    }
}
