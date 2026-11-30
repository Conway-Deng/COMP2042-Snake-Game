package com.comp2042.view;

import com.comp2042.Main;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/** Loads the FXML menu and manages the game and menu windows. */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private AnchorPane root;

    private Stage gameStage;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /** Creates a window manager with a stage ready for the menu. */
    public ViewManager() {
    }

    /** Loads the FXML layout and shows the main menu. */
    public void initalizeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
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
        gameStage.setResizable(false);
    }

    /**
     * Provides the current or most recently created game window.
     * @return the game stage, or null before one is created
     */
    public Stage getGameStage() {
        return gameStage;
    }
}
