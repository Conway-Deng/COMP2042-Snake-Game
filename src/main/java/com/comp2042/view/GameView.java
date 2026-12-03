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
import javafx.scene.layout.HBox;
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
import java.util.List;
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
    private Label bonusLabel;
    private List<Point> gateCells = List.of();
    private Label controlsLabel;
    private VBox statusPanel;
    private Level level;
    private boolean finalLevel;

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
        pane.getChildren().addAll(gridCanvas, gameOverLabel, gameWonLabel);
        pane.setPadding(new Insets(20));
        StackPane.setAlignment(gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameWonLabel, Pos.TOP_CENTER);
    }

    /**
     * Places scores and controls above the board, with space for challenge progress.
     * @param pane root layout of the game window
     */
    public void attachStatusPanel(BorderPane pane) {
        levelLabel = new Label();
        progressLabel = new Label();
        controlsLabel = new Label();
        bonusLabel = new Label();
        bonusLabel.setManaged(false);
        bonusLabel.setVisible(false);
        levelLabel.setId("challengeTitle");
        levelLabel.setManaged(false);
        levelLabel.setVisible(false);
        progressLabel.setManaged(false);
        progressLabel.setVisible(false);
        HBox scores = new HBox(16, scoreLabel, progressLabel);
        scores.setAlignment(Pos.CENTER);
        statusPanel = new VBox(4, levelLabel, scores, bonusLabel, controlsLabel);
        statusPanel.getStyleClass().add("statusPanel");
        statusPanel.getStylesheets().add("resources/views/styling.css");
        statusPanel.setAlignment(Pos.CENTER);
        statusPanel.setPadding(new Insets(12));
        pane.setTop(statusPanel);
    }

    /**
     * Sets the level title and chooses the round completion message.
     * @param level map being played
     * @param number one-based level number
     * @param total number of levels in the challenge
     */
    public void showLevel(Level level, int number, int total) {
        this.level = level;
        gateCells = level.getGateCells();
        bonusLabel.setManaged(level.hasGate());
        bonusLabel.setVisible(level.hasGate());
        levelLabel.setManaged(true);
        levelLabel.setVisible(true);
        progressLabel.setManaged(true);
        progressLabel.setVisible(true);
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
        if (statusPanel != null) {
            availableHeight -= statusPanel.getHeight() + 40;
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

        double cellSize = game.getMultiplier() * fullScale;
        if (level != null && level.hasGate() && game.getCoinsCollected() >= level.getGateTarget()) {
            gc.setFill(Color.web("#b1e6d7"));
            for (Point cell : gateCells) {
                gc.fillRect(cell.x * cellSize, cell.y * cellSize, cellSize, cellSize);
            }
        }
        Point coinPosition = coin.getPos();
        gc.drawImage(coinImage(coin), coinPosition.x * cellSize, coinPosition.y * cellSize,
                cellSize - 3 * fullScale, cellSize - 3 * fullScale);

        List<Point> body = snek.getBody();
        Point tail = body.get(0);
        turnArray[tail.x][tail.y] = 0;
        for (int index = 0; index < body.size(); index++) {
            drawBody(snek, body, index);
        }
        drawSprite(snakeHead, snek.getHead(), snek.getSnakeDir());

        for (Point point : obstacle.getObstacles()) {
            gc.setFill(level != null && level.isGateCell(point) ? Color.web("#a14b00") : Color.BLACK);
            gc.fillRect(point.x * cellSize, point.y * cellSize, cellSize, cellSize);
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
     * Draws one rotated sprite on the board at the current scale.
     * @param sprite image to rotate
     * @param cell board position
     * @param angle rotation in degrees
     */
    private void drawSprite(ImageView sprite, Point cell, int angle) {
        sprite.setRotate(angle);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = sprite.snapshot(params, null);
        double cellSize = game.getMultiplier() * fullScale;
        gc.drawImage(rotatedImage, cell.x * cellSize, cell.y * cellSize, cellSize, cellSize);
    }

    /**
     * Selects the tail, bend or straight sprite for a segment of this frame.
     * @param snek snake supplying the segment orientation
     * @param body ordered positions read once for this frame
     * @param index segment index counted from the tail
     */
    private void drawBody(Snake snek, List<Point> body, int index) {
        Point cell = body.get(index);
        if (index == 0) {
            int angle = body.size() == 1 ? snek.getSnakeDir() : tailAngle(cell, body.get(1));
            drawSprite(snakeTail, cell, angle);
        } else if (turnArray[cell.x][cell.y] != 0) {
            drawSprite(snakeTurn, cell, 90 * turnArray[cell.x][cell.y]);
        } else {
            drawSprite(snakeBody, cell, snek.getBodyDir(index));
        }
    }

    /**
     * Finds the tail sprite rotation from two consecutive cells, including across a board edge.
     * @param tail last cell of the snake
     * @param next body cell towards the head
     * @return rotation in degrees
     */
    static int tailAngle(Point tail, Point next) {
        int dx = next.x - tail.x;
        int dy = next.y - tail.y;
        // Consecutive cells more than one coordinate apart meet across opposite edges.
        if (Math.abs(dx) > 1 || Math.abs(dy) > 1) {
            dx = -dx;
            dy = -dy;
        }
        if (dy < 0) {
            return 0;
        }
        if (dy > 0) {
            return 180;
        }
        return dx < 0 ? 270 : 90;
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
        gameOverLabel.setVisible(snek.getDead());
        if (snek.getDead()) {
            controlsLabel.setText("Tab: retry   |   Esc: menu");
        }
    }

    /** Shows the available next action when the round has been won. */
    public void gameWon() {
        gameWonLabel.setVisible(game.gameWon());
        if (game.gameWon()) {
            controlsLabel.setText(level != null && !finalLevel
                    ? "Enter: next level   |   Tab: retry   |   Esc: menu"
                    : "Tab: retry   |   Esc: menu");
        }
    }

    /** Tells the player how to move from the starting position. */
    public void showReady() {
        controlsLabel.setText("Press Left, Up or Down to start");
    }

    /** Displays the available controls while the snake is moving. */
    public void showPlaying() {
        controlsLabel.setText("Arrows: steer   |   P: pause   |   Tab: retry   |   Esc: menu");
    }

    /** Makes the paused state visible and tells the player how to resume. */
    public void showPaused() {
        controlsLabel.setText("Paused  |  Press a valid arrow to resume");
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
            if (game.hasEarnedShortcutBonus()) {
                bonusLabel.setText("Shortcut crossed: +" + Game.SHORTCUT_BONUS + " points");
            } else if (collected >= level.getGateTarget()) {
                bonusLabel.setText("Gate open: cross the green gap for +" + Game.SHORTCUT_BONUS);
            } else {
                bonusLabel.setText("The brown gate opens at " + level.getGateTarget() + " coins");
            }
        }
        progressLabel.setText(progress);
    }
}
