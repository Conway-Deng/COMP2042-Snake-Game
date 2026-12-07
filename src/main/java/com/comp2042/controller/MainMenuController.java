package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Game;
import com.comp2042.view.ArenaView;
import com.comp2042.view.GameAudio;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Slider;
import javafx.stage.WindowEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Starts Classic training and opens Arena when the player chooses the next level. */
public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;

    /** Labels and setting codes for the original Classic difficulties. */
    private enum ClassicDifficulty {
        EASY('E', "Easy · Wrap edges"),
        NORMAL('N', "Normal · Original speed"),
        HARD('H', "Hard · Faster movement");

        private final char code;
        private final String label;

        /**
         * Associates a menu label with an original difficulty setting.
         * @param code difficulty code accepted by Game
         * @param label description shown in the menu
         */
        ClassicDifficulty(char code, String label) {
            this.code = code;
            this.label = label;
        }

        /**
         * Provides the option text shown by the choice box.
         * @return the Classic difficulty label
         */
        @Override
        public String toString() {
            return label;
        }
    }

    @FXML
    private ChoiceBox<ClassicDifficulty> difficultyPicker;
    @FXML
    private Slider volumeSlider;
    @FXML
    private CheckBox soundToggle;
    private final GameAudio audio = Main.getAudio();
    private final ViewManager viewManager = Main.getViewManager();

    /** Selects Normal and connects the shared sound controls. */
    @FXML
    private void initialize() {
        difficultyPicker.getItems().setAll(ClassicDifficulty.values());
        difficultyPicker.setValue(ClassicDifficulty.NORMAL);
        audio.setSoundEnabled(soundToggle.isSelected());
        audio.setVolume(volumeSlider.getValue() / 100.0);
        soundToggle.selectedProperty().addListener((observable, wasSelected, selected) ->
                audio.setSoundEnabled(selected));
        volumeSlider.valueProperty().addListener((observable, previous, value) ->
                audio.setVolume(value.doubleValue() / 100.0));
    }

    /** Opens a new game when the player presses Start and closes the menu window. */
    public void handleStart() {
        launchSnake();
    }

    /**
     * Replaces the Classic scene with a fresh Arena match after training.
     * @param gameStage current game window
     */
    private void launchArena(Stage gameStage) {
        ArenaView arena = new ArenaView();
        Scene scene = new Scene(arena);
        ArenaController controller = new ArenaController(arena, gameStage);
        scene.setOnKeyPressed(controller::handle);
        gameStage.setScene(scene);
        arena.requestFocus();
    }

    /**
     * Creates the game, attaches its controls and shows the board.
     */
    private void launchSnake() {
        viewManager.initGameStage();
        Stage gameStage = viewManager.getGameStage();
        Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, difficultyPicker.getValue().code);
        GameView gameView = new GameView(game);
        gameView.makeScene();

        StackPane gamePane = new StackPane();
        gameView.attachTo(gamePane);

        BorderPane layout = new BorderPane(gamePane);
        gameView.attachStatusPanel(layout);
        Scene scene = new Scene(layout);

        GameController controller = new GameController(game, gameView, gameStage, audio,
                () -> launchArena(gameStage));
        gameView.setNextLevelAction(controller::openNextLevel);
        scene.setOnKeyPressed(controller::handle);
        showGame(gameStage, scene);
    }

    /**
     * Shows the game window and restores the menu when it closes.
     * @param gameStage game window
     * @param scene scene to install
     */
    private void showGame(Stage gameStage, Scene scene) {
        gameStage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> viewManager.getPrimaryStage().show());
        gameStage.setScene(scene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }
}
