package com.comp2042.view;

import com.comp2042.model.Coin;
import com.comp2042.model.Game;
import com.comp2042.model.Level;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.HashMap;
import java.util.Map;

/** Draws the board and shows the score and game status. */
public class GameView {
    private final Map<String, Image> coinImages = new HashMap<>();
    private final ImageView snakeHead = new ImageView(new Image("resources/views/res/snakehead.png"));
    private final ImageView snakeBody = new ImageView(new Image("resources/views/res/snakebody.png"));
    private final ImageView snakeTurn = new ImageView(new Image("resources/views/res/snaketurnleft.png"));
    private final ImageView snakeTail = new ImageView(new Image("resources/views/res/snaketail.png"));


    private Canvas gridCanvas;
    private GraphicsContext gc;

    private Label gameOverLabel;
    private Label gameWonLabel;
    private Label scoreLabel;
    private Label levelLabel;
    private Label progressLabel;
    private Label controlsLabel;
    private VBox challengeHud;
    private Level level;
    private boolean finalLevel;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private int[][] turnArray;

    /**
     * Creates a view for a board and loads its snake sprites.
     * @param game the game that supplies board size, scale and score
     */
    public GameView(Game game) {
        this.game = game;
        clearTurns();
    }

    /** Creates the canvas and status labels using the board dimensions. */
    public void makeScene() {
        initX = game.getWidth() * game.getMultiplier();
        initY = game.getHeight() * game.getMultiplier();
        gridCanvas = new Canvas(initX, initY);
        gc = gridCanvas.getGraphicsContext2D();

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label("Score: " + game.getScorePoints());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setVisible(true);
    }

    /**
     * Places the canvas and status labels in the game layout.
     * @param pane the layout container in the game scene
     */
    public void attachTo(StackPane pane) {
        pane.getChildren().addAll(gridCanvas, gameOverLabel, gameWonLabel, scoreLabel);
        pane.setPadding(new Insets(20));
        StackPane.setAlignment(gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameWonLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(scoreLabel, Pos.BOTTOM_CENTER);
    }

    /**
     * Places the level, progress and control labels above a challenge board.
     * @param pane root layout of the challenge window
     */
    public void attachChallengeHud(BorderPane pane) {
        levelLabel = new Label();
        progressLabel = new Label();
        controlsLabel = new Label();
        levelLabel.setId("challengeTitle");
        challengeHud = new VBox(4, levelLabel, progressLabel, controlsLabel);
        challengeHud.getStyleClass().add("challengeHud");
        challengeHud.getStylesheets().add("resources/views/styling.css");
        challengeHud.setAlignment(Pos.CENTER);
        challengeHud.setPadding(new Insets(12));
        pane.setTop(challengeHud);
    }

    /**
     * Sets the level title and chooses the round completion message.
     * @param level map being played
     * @param number one-based level number
     * @param total number of levels in the challenge
     */
    public void showLevel(Level level, int number, int total) {
        this.level = level;
        finalLevel = number == total;
        levelLabel.setText("Level " + number + " / " + total + "  |  " + level.getName());
        gameWonLabel.setText(finalLevel ? "CHALLENGE COMPLETE" : "LEVEL CLEAR");
    }

    /**
     * Switches screen modes, resizes the canvas and redraws the current board.
     * @param fullScreen whether to enter full-screen mode
     * @param primaryStage the game window to resize
     * @param obstacle current blocked cells
     * @param snek current snake to draw
     * @param coin current coin to draw
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double availableHeight = Screen.getPrimary().getVisualBounds().getHeight();
        double availableWidth = Screen.getPrimary().getVisualBounds().getWidth();
        if (challengeHud != null) {
            availableHeight -= challengeHud.getHeight() + 40;
            availableWidth -= 40;
        }
        double xScaling = availableHeight / initY;
        double yScaling = availableWidth / initX;

        if (fullScreen && !fullsize) {
            if (xScaling < yScaling) {
                fullScale = xScaling;
            } else {
                fullScale = yScaling;
            }
            gridCanvas.setWidth(gridCanvas.getWidth() * fullScale);
            gridCanvas.setHeight(gridCanvas.getHeight() * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        gameOverLabel.setStyle(fullScreen ? "-fx-font-size: 50;" : "");
        gameWonLabel.setStyle(fullScreen && level == null ? "-fx-font-size: 50;" : "");
        scoreLabel.setStyle(fullScreen ? "-fx-font-size: 35;" : "");
        drawGrid(coin, snek, obstacle);
    }

    /**
     * Redraws the board, coin, snake and obstacles.
     * @param coin current coin to draw
     * @param snek current snake to draw
     * @param obstacle current blocked cells
     */
    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle) {
        gc.setFill(Color.web("feffe4"));
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(coinImage(coin), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        int bodyIndex = 0;
        for (Point point : snek.getBody()) {
            drawBody(snek, point, bodyIndex);
            bodyIndex++;
        }

        drawHead(snek);

        for (Point point : obstacle.getObstacles()) {
            gc.setFill(level != null && level.isGateCell(point) ? Color.web("#a14b00") : Color.BLACK);
            gc.fillRect(point.x * game.getMultiplier() * fullScale, point.y * game.getMultiplier() * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
        }
    }

    /**
     * Loads a coin sprite once and reuses it for later frames.
     * @param coin the coin whose sprite is needed
     * @return the image for that coin type
     */
    private Image coinImage(Coin coin) {
        String path = coin.getImagePath();
        if (!coinImages.containsKey(path)) {
            coinImages.put(path, new Image(path));
        }
        return coinImages.get(path);
    }

    /**
     * Draws the head sprite at the current position and heading.
     * @param snek the snake whose head to draw
     */
    private void drawHead(Snake snek) {
        snakeHead.setRotate(snek.getSnakeDir());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = snakeHead.snapshot(params, null);
        gc.drawImage(rotatedImage, (snek.getHead().x * game.getMultiplier()) * fullScale, (snek.getHead().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
    }

    /**
     * Chooses a tail, straight or corner sprite for one body segment.
     * @param snek the snake that owns the segment
     * @param point the segment's board position
     * @param index the segment's index from the tail
     */
    private void drawBody(Snake snek, Point point, int index) {
        Image rotatedImage;
        if (snek.getBody().size() <= 1) {
            snakeTail.setRotate(snek.getSnakeDir());
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snakeTail.snapshot(params, null);
        } else if (index == 0) {
            int rotateTail;
            if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() - 1) {
                rotateTail = 0;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() + 1) {
                rotateTail = 180;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() - 1 && snek.getBody().get(1).getY() == snek.getBody().get(0).getY()) {
                rotateTail = 270;
            } else {
                rotateTail = 90;
            }
            snakeTail.setRotate(rotateTail);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snakeTail.snapshot(params, null);
        } else if (index > 0 && (turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()] != 0)) {
            snakeTurn.setRotate(90 * turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()]);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snakeTurn.snapshot(params, null);
        } else {
            snakeBody.setRotate(snek.getBodyDir(index));
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snakeBody.snapshot(params, null);
        }

        if (turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] != 0) {
            turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] = 0;
        }

        gc.drawImage(rotatedImage, (point.x * game.getMultiplier()) * fullScale, (point.y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
    }

    /** Forgets the old corner positions when starting or restarting a round. */
    public void clearTurns() {
        turnArray = new int[game.getWidth()][game.getHeight()];
    }

    /**
     * Records a corner at the current head position so the body follows it on later frames.
     * @param snek the snake at the turn cell
     * @param lastKey direction before the turn
     * @param key direction after the turn
     */
    public void turnDir(Snake snek, KeyCode lastKey, KeyCode key) {
        if ((lastKey == KeyCode.LEFT && key == KeyCode.UP) || (lastKey == KeyCode.DOWN && key == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 2;
        } else if ((lastKey == KeyCode.LEFT && key == KeyCode.DOWN) || (lastKey == KeyCode.UP && key == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 3;
        } else if ((lastKey == KeyCode.RIGHT && key == KeyCode.UP) || (lastKey == KeyCode.DOWN && key == KeyCode.LEFT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 1;
        } else if ((lastKey == KeyCode.UP && key == KeyCode.LEFT) || (lastKey == KeyCode.RIGHT && key == KeyCode.DOWN)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 4;
        } else turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 0;
    }

    /**
     * Updates the loss message after a collision or restart.
     * @param snek the snake whose survival state to check
     */
    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    /** Shows or hides the victory message using the current game state. */
    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    /** Refreshes points and, in challenge mode, progress and shortcut information. */
    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints());
        if (level == null) {
            return;
        }

        int collected = game.getCoinsCollected();
        String progress = "Coins: " + collected + " / " + level.getCoinTarget();
        if (level.hasGate()) {
            progress += collected >= level.getGateTarget()
                    ? "  |  Shortcut open"
                    : "  |  Shortcut opens at " + level.getGateTarget();
        }
        progressLabel.setText(progress);
        if (game.gameWon() && !finalLevel) {
            controlsLabel.setText("Enter: next level   |   Tab: retry   |   Esc: menu");
        } else {
            controlsLabel.setText("Arrows: move   |   P: pause   |   Tab: retry   |   Esc: menu");
        }
    }

}
