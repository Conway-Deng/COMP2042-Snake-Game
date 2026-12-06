package com.comp2042.controller;

import com.comp2042.model.Arena;
import com.comp2042.view.ArenaView;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Connects keyboard input and the JavaFX clock to a five-snake match. */
public final class ArenaController {
    private final ArenaView view;
    private final Stage stage;
    private final Timeline timer = new Timeline(new KeyFrame(Duration.millis(Arena.CLOCK_PULSE_MS), event -> advance()));
    private Arena arena;
    private KeyCode lastMove;
    private KeyCode requested;

    /**
     * Prepares the first arena match and stops its clock when the window closes.
     * @param view arena display
     * @param stage arena window
     */
    public ArenaController(ArenaView view, Stage stage) {
        this.view = view;
        this.stage = stage;
        timer.setCycleCount(Animation.INDEFINITE);
        stage.setOnHidden(event -> {
            timer.stop();
            view.finishMovement();
        });
        reset();
    }

    /**
     * Handles steering and round controls on the arena scene.
     * @param event key press from the player
     */
    public void handle(KeyEvent event) {
        KeyCode key = GameController.steeringKey(event.getCode());
        if (key == KeyCode.ESCAPE) {
            stage.close();
        } else if (key == KeyCode.PLUS || key == KeyCode.ADD || (key == KeyCode.EQUALS && event.isShiftDown())) {
            stage.setFullScreen(true);
        } else if (key == KeyCode.MINUS || key == KeyCode.SUBTRACT) {
            stage.setFullScreen(false);
        } else if (key == KeyCode.TAB) {
            reset();
            event.consume();
        } else if (key == KeyCode.P && timer.getStatus() == Animation.Status.RUNNING) {
            timer.pause();
            view.render(arena, "Paused. Use arrows or WASD to resume.");
            view.finishMovement();
        } else if (key.isArrowKey() && arena.getResult() == Arena.Result.PLAYING) {
            KeyCode next = GameController.directionAfterPress(lastMove, requested, key);
            if (next != null) {
                requested = next;
                timer.play();
            }
        }
    }

    /** Creates a fresh match and waits for the first direction key. */
    private void reset() {
        timer.stop();
        arena = new Arena();
        lastMove = KeyCode.UP;
        requested = lastMove;
        view.render(arena, "You are P. Be the last snake alive to win.");
        view.requestFocus();
    }

    /** Moves the snakes one turn, redraws the board and stops the timer at the result. */
    private void advance() {
        char direction = switch (requested) {
            case UP -> 'U';
            case DOWN -> 'D';
            case LEFT -> 'L';
            case RIGHT -> 'R';
            default -> throw new IllegalStateException("Expected an arrow key");
        };
        boolean playerDue = arena.playerMovesOnNextPulse();
        if (!arena.advanceClock(direction)) {
            return;
        }
        if (playerDue) {
            lastMove = switch (arena.playerHeading()) {
                case 'U' -> KeyCode.UP;
                case 'D' -> KeyCode.DOWN;
                case 'L' -> KeyCode.LEFT;
                default -> KeyCode.RIGHT;
            };
            requested = lastMove;
        }
        Arena.Result result = arena.getResult();
        view.render(arena, switch (result) {
            case PLAYING -> "Use your body to block rivals. Eat the coins they drop.";
            case WON -> "You win! Every rival crashed.";
            case LOST -> "You crashed. Press Tab to try again.";
            case DRAW -> "Draw. All remaining snakes crashed together.";
        });
        if (result != Arena.Result.PLAYING) {
            timer.stop();
        }
    }
}
