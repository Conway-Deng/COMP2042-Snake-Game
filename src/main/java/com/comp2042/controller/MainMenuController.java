package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Game;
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

/** Opens classic play using the volume chosen in the menu. */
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
        gameStage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> viewManager.getPrimaryStage().show());
        scene.setOnKeyPressed(controller::handle);
        gameStage.setScene(scene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }
}
