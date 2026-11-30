package com.comp2042;

import com.comp2042.view.ViewManager;

import javafx.application.Application;
import javafx.stage.Stage;

/** Starts the JavaFX application and main menu. */
public class Main extends Application {

    private static ViewManager viewManager;

    /**
     * Creates the window manager and opens the main menu.
     * @param primaryStage the primary stage supplied by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initalizeMainMenu();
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
