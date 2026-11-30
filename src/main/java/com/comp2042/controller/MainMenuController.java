package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Game;
import com.comp2042.model.Level;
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

import java.util.List;

/** Opens classic or challenge play using the volume chosen in the menu. */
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
        launchSnake(List.of());
    }

    /** Opens the two fixed challenge maps in play order. */
    public void handleChallenge() {
        launchSnake(Level.challengeLevels());
    }

    /**
     * Creates the selected game, attaches its controls and shows the board.
     * @param levels ordered challenge maps, or an empty list for classic play
     */
    private void launchSnake(List<Level> levels) {
        viewManager.initGameStage();
        Stage gameStage = viewManager.getGameStage();
        // Keep random power-ups out of fixed challenge maps.
        Game game = new Game(X_VALUE, Y_VALUE, levels.isEmpty() && POWER_UP, DIFFICULTY);
        GameView gameView = new GameView(game);
        gameView.makeScene();

        StackPane gamePane = new StackPane();
        gameView.attachTo(gamePane);

        Scene scene;
        if (levels.isEmpty()) {
            scene = new Scene(gamePane, game.getWidth() * game.getMultiplier(),
                    game.getHeight() * game.getMultiplier());
        } else {
            BorderPane challengePane = new BorderPane(gamePane);
            gameView.attachChallengeHud(challengePane);
            scene = new Scene(challengePane);
        }

        audio.setVolume(volumeSlider.getValue() / 100.0);
        GameController controller = new GameController(game, gameView, gameStage, levels, audio);
        gameStage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> viewManager.getPrimaryStage().show());
        scene.setOnKeyPressed(controller::handle);
        gameStage.setScene(scene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }
}
