package com.comp2042.view;

import com.comp2042.model.Coin;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Draws the board and shows the score and game status. */
public class GameView {

    private final Map<String, Image> coinImages = new HashMap<>();
    private final SnakeSprites snakeSprites = new SnakeSprites();

    private Canvas gridCanvas;
    private BoardPane board;
    private Coin displayedCoin;
    private Snake displayedSnake;
    private Obstacle displayedWalls;
    private GraphicsContext gc;

    private Label gameOverLabel;
    private Label gameWonLabel;
    private Label scoreLabel;
    private Label controlsLabel;
    private Label levelProgressLabel;
    private Button nextLevelButton;

    private final Game game;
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
        gridCanvas = new Canvas(game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());
        gc = gridCanvas.getGraphicsContext2D();
        board = new BoardPane(gridCanvas, this::redrawBoard);
        board.setGridSize(game.getWidth(), game.getHeight(), game.getMultiplier());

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
        pane.setMinSize(0, 0);
        pane.getChildren().add(board);
        board.getChildren().addAll(gameOverLabel, gameWonLabel);
        for (Label label : List.of(gameOverLabel, gameWonLabel)) {
            label.setMinWidth(0);
            label.setWrapText(true);
            label.setTextAlignment(TextAlignment.CENTER);
        }
        StackPane.setAlignment(gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameWonLabel, Pos.TOP_CENTER);
    }

    /**
     * Places scores and controls above the board.
     * @param pane root layout of the game window
     */
    public void attachStatusPanel(BorderPane pane) {
        controlsLabel = new Label();
        controlsLabel.setMinWidth(0);
        controlsLabel.setWrapText(true);
        controlsLabel.setTextAlignment(TextAlignment.CENTER);
        levelProgressLabel = new Label();
        levelProgressLabel.setId("levelProgress");
        levelProgressLabel.setMinWidth(0);
        levelProgressLabel.setWrapText(true);
        levelProgressLabel.setTextAlignment(TextAlignment.CENTER);
        nextLevelButton = new Button("Next Level");
        nextLevelButton.setId("nextLevel");
        nextLevelButton.getStyleClass().add("startAndQuitBtn");
        nextLevelButton.setPrefSize(150, 36);
        nextLevelButton.managedProperty().bind(nextLevelButton.visibleProperty());
        VBox statusPanel = new VBox(4, levelProgressLabel, scoreLabel, controlsLabel, nextLevelButton);
        statusPanel.getStyleClass().add("statusPanel");
        statusPanel.getStylesheets().add("resources/views/styling.css");
        statusPanel.setAlignment(Pos.CENTER);
        statusPanel.setPadding(new Insets(12));
        pane.setTop(statusPanel);
    }

    /**
     * Connects the unlocked button to the game controller.
     * @param action operation to run when the player selects the next level
     */
    public void setNextLevelAction(Runnable action) {
        nextLevelButton.setOnAction(event -> action.run());
    }

    /** Shows the next training coin or reveals the button for Level 2. */
    public void updateLevelProgress() {
        int collected = game.getTrainingCoinsCollected();
        nextLevelButton.setVisible(game.isArenaUnlocked());
        if (game.isArenaUnlocked()) {
            levelProgressLabel.setText("Level 2 Unlocked | Keep playing or enter Arena");
            return;
        }
        String nextCoin = switch (collected) {
            case 0 -> "Red: grow";
            case 1 -> "Gold: score bonus";
            case 2 -> "Blue: cross the border";
            case 3 -> "Rainbow: move faster";
            default -> "Silver: adds walls";
        };
        levelProgressLabel.setText("Level 1 | " + collected + " / " + Game.TRAINING_COINS
                + " colours collected | " + nextCoin);
    }

    /**
     * Redraws the board, coin, snake and obstacles.
     * @param coin current coin to draw
     * @param snek current snake to draw
     * @param obstacle current blocked cells
     */
    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle) {
        displayedCoin = coin;
        displayedSnake = snek;
        displayedWalls = obstacle;
        redrawBoard();
    }

    /** Redraws the current Classic board after the scene or game state changes. */
    private void redrawBoard() {
        Snake snek = displayedSnake;
        if (snek == null || board.getCellSize() == 0) {
            return;
        }
        Coin coin = displayedCoin;
        Obstacle obstacle = displayedWalls;
        gc.setFill(SnakeSprites.BOARD_COLOR);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        double cellSize = board.getCellSize();
        Point coinPosition = coin.getPos();
        gc.drawImage(coinImage(coin), coinPosition.x * cellSize, coinPosition.y * cellSize,
                cellSize * 0.85, cellSize * 0.85);

        List<Point> body = snek.getBody();
        Point tail = body.get(0);
        turnArray[tail.x][tail.y] = 0;
        for (int index = 0; index < body.size(); index++) {
            drawBody(snek, body, index);
        }
        drawSprite(snakeSprites.head, snek.getHead(), snek.getSnakeDir());

        gc.setFill(Color.BLACK);
        for (Point point : obstacle.getObstacles()) {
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
    private void drawSprite(Image sprite, Point cell, int angle) {
        SnakeSprites.draw(gc, sprite, cell, angle, board.getCellSize());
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
            drawSprite(snakeSprites.tail, cell, angle);
        } else if (turnArray[cell.x][cell.y] != 0) {
            drawSprite(snakeSprites.turn, cell, 90 * turnArray[cell.x][cell.y]);
        } else {
            drawSprite(snakeSprites.body, cell, snek.getBodyDir(index));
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

    /**
     * Shows the available next action when the round has been won.
     */
    public void gameWon() {
        gameWonLabel.setVisible(game.gameWon());
        if (game.gameWon()) {
            controlsLabel.setText("Tab: retry   |   Esc: menu");
        }
    }

    /** Tells the player how to move from the starting position. */
    public void showReady() {
        controlsLabel.setText("Press Left, Up or Down (A, W or S) to start");
    }

    /** Displays the available controls while the snake is moving. */
    public void showPlaying() {
        controlsLabel.setText("Arrows/WASD: steer   |   P: pause   |   Tab: retry   |   Esc: menu");
    }

    /** Makes the paused state visible and tells the player how to resume. */
    public void showPaused() {
        controlsLabel.setText("Paused  |  Use arrows or WASD to resume");
    }

    /** Refreshes the score displayed above the classic board. */
    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints());
    }
}
