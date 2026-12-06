package com.comp2042;

import com.comp2042.view.GameAudio;
import com.comp2042.view.ViewManager;

import javafx.application.Application;
import javafx.stage.Stage;

/** Starts the JavaFX application and main menu. */
public class Main extends Application {

    private static final GameAudio audio = new GameAudio();
    private static ViewManager viewManager;

    /**
     * Creates the window manager and opens the main menu.
     * @param primaryStage the primary stage supplied by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initalizeMainMenu();
        audio.startMusic();
    }

    /** Releases the background music player when the application exits. */
    @Override
    public void stop() {
        audio.disposeMusic();
    }

    /**
     * Provides the audio service shared by the menu and game.
     * @return the audio service for this application
     */
    public static GameAudio getAudio() {
        return audio;
    }

    /**
     * Launches the JavaFX runtime.
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Provides the window manager used by both screens.
     * @return the manager created at startup, or null before startup
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
