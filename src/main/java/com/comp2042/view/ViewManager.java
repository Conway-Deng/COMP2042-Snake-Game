package com.comp2042.view;

import com.comp2042.Main;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;

/** Loads the FXML menu and manages the game and menu windows. */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private Parent root;

    private Stage gameStage;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /** Creates a window manager with a stage ready for the menu. */
    public ViewManager() {
    }

    /**
     * Registers a bundled typeface before the menu stylesheet selects its family.
     * @param filename font file in the view resources
     */
    private void loadFont(String filename) {
        try (InputStream stream = Main.class.getResourceAsStream("/resources/views/res/" + filename)) {
            if (stream == null || Font.loadFont(stream, 18) == null) {
                System.err.println("Could not load font: " + filename);
            }
        } catch (IOException exception) {
            System.err.println("Could not read font: " + filename);
        }
    }

    /** Loads the FXML layout and shows the main menu. */
    public void initalizeMainMenu() {
        loadFont("SFPixelate.ttf");
        loadFont("SFPixelateShaded-Bold.ttf");
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setMinWidth(360);
        primaryStage.setMinHeight(330);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Provides the window used by the main menu.
     * @return the menu stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /** Creates and configures the stage for a new game. */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setMinWidth(380);
        gameStage.setMinHeight(380);
        new SquareGameWindow(gameStage).install();
    }

    /**
     * Provides the current or most recently created game window.
     * @return the game stage, or null before one is created
     */
    public Stage getGameStage() {
        return gameStage;
    }

    /** Keeps ordinary game windows square while allowing the operating system to fill the screen. */
    private static final class SquareGameWindow {
        private final Stage stage;
        private double lastSide;
        private boolean resizeQueued;

        /**
         * Tracks the normal size of a game stage.
         * @param stage stage whose size is managed
         */
        private SquareGameWindow(Stage stage) {
            this.stage = stage;
        }

        /**
         * Listens for stage size and window-mode changes so they can be handled together.
         */
        private void install() {
            stage.addEventHandler(WindowEvent.WINDOW_SHOWN, event -> queueResize());
            stage.widthProperty().addListener((value, before, after) -> queueResize());
            stage.heightProperty().addListener((value, before, after) -> queueResize());
            stage.maximizedProperty().addListener((value, before, after) -> queueResize());
            stage.fullScreenProperty().addListener((value, before, after) -> queueResize());
        }

        /** Schedules one resize after the current window changes have settled. */
        private void queueResize() {
            if (resizeQueued || !stage.isShowing() || stage.isMaximized() || stage.isFullScreen()) {
                return;
            }
            resizeQueued = true;
            Platform.runLater(this::fitSquare);
        }

        /** Fits a normal game window to a square within the available screen area. */
        private void fitSquare() {
            resizeQueued = false;
            if (!stage.isShowing() || stage.isMaximized() || stage.isFullScreen()) {
                return;
            }
            double width = stage.getWidth();
            double height = stage.getHeight();
            // If either edge was dragged, use the side with the larger change.
            double requested = Math.abs(width - lastSide) >= Math.abs(height - lastSide) ? width : height;
            double minSide = stage.getMinWidth();
            Screen screen = Screen.getScreensForRectangle(stage.getX(), stage.getY(), width, height)
                    .stream().findFirst().orElse(Screen.getPrimary());
            Rectangle2D usable = screen.getVisualBounds();
            double maxSide = Math.max(minSide, Math.min(usable.getWidth(), usable.getHeight()));
            lastSide = Math.clamp(requested, minSide, maxSide);
            // Allow the window manager to round to the nearest pixel.
            if (Math.abs(width - lastSide) > 1) {
                stage.setWidth(lastSide);
            }
            if (Math.abs(height - lastSide) > 1) {
                stage.setHeight(lastSide);
            }
        }
    }
}
