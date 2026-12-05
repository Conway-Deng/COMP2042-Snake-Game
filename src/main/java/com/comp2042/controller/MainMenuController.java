package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Game;
import com.comp2042.view.ArenaView;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import com.comp2042.view.GameAudio;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Slider;
import javafx.stage.WindowEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Opens Classic play and the five-snake arena. */
public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;
    private static final char DIFFICULTY = 'N';

    @FXML
    private Slider volumeSlider;
    private final GameAudio audio = new GameAudio();
    private final ViewManager viewManager = Main.getViewManager();

    /** Opens a new game when the player presses Start and closes the menu window. */
    public void handleStart() {
        launchSnake();
    }

    /** Opens a match with one player and four computer-controlled opponents. */
    public void handleArena() {
        viewManager.initGameStage();
        Stage gameStage = viewManager.getGameStage();
        ArenaView arena = new ArenaView();
        Scene scene = new Scene(arena);
        ArenaController controller = new ArenaController(arena, gameStage);
        scene.setOnKeyPressed(controller::handle);
        showGame(gameStage, scene);
        arena.requestFocus();
    }

    /**
     * Creates the game, attaches its controls and shows the board.
     */
    private void launchSnake() {
        viewManager.initGameStage();
        Stage gameStage = viewManager.getGameStage();
        Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, DIFFICULTY);
        GameView gameView = new GameView(game);
        gameView.makeScene();

        StackPane gamePane = new StackPane();
        gameView.attachTo(gamePane);

        BorderPane layout = new BorderPane(gamePane);
        gameView.attachStatusPanel(layout);
        Scene scene = new Scene(layout);

        audio.setVolume(volumeSlider.getValue() / 100.0);
        GameController controller = new GameController(game, gameView, gameStage, audio);
        scene.setOnKeyPressed(controller::handle);
        showGame(gameStage, scene);
    }

    private void showGame(Stage gameStage, Scene scene) {
        gameStage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> viewManager.getPrimaryStage().show());
        gameStage.setScene(scene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }
}
