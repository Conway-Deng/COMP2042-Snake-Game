package com.comp2042.view;

import com.comp2042.model.Arena;
import com.comp2042.model.ArenaItem;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.awt.Point;
import java.util.List;
import java.util.EnumMap;

/** Draws the arena and shows match progress without changing game state. */
public final class ArenaView extends BorderPane {
    private static final int CELL = 25;
    private static final int VISIBLE_CELLS = 21;
    private static final Color LABEL_COLOR = Color.web("#263527");
    private static final String HUD_FONT = "SF Pixelate";
    private static final Color PLAYER_MARKER = Color.web("#2b6490");
    private static final Color RIVAL_MARKER = Color.web("#a52828");
    private final SnakeSprites snakeSprites = new SnakeSprites();
    private final Image redCoin = loadCoin("redcoin");
    private final Image goldCoin = loadCoin("goldcoin");
    private final Canvas board = new Canvas(VISIBLE_CELLS * CELL, VISIBLE_CELLS * CELL);
    private final Label status = new Label();
    private final Label hint = new Label();
    private final BoardPane boardPane = new BoardPane(board, this::redrawBoard);
    private final EnumMap<ArenaItem, Image> itemIcons = new EnumMap<>(ArenaItem.class);
    private Arena displayedArena;

    /** Builds the board and the replay controls shown above it. */
    public ArenaView() {
        for (ArenaItem item : ArenaItem.values()) {
            itemIcons.put(item, pickupIcon(item));
        }
        boardPane.setGridSize(VISIBLE_CELLS, VISIBLE_CELLS, CELL);
        setFocusTraversable(true);
        setStyle("-fx-background-color: white;");
        status.setTextFill(Color.web("#263527"));
        status.setFont(Font.font(HUD_FONT, 19));
        hint.setTextFill(LABEL_COLOR);
        hint.setFont(Font.font(HUD_FONT, 13));
        Label controls = new Label("Arrows/WASD: steer   |   M: magnet   |   P: pause   |   Tab: retry   |   Esc: menu");
        controls.setTextFill(LABEL_COLOR);
        controls.setFont(Font.font(HUD_FONT, 13));
        for (Label label : List.of(status, hint, controls)) {
            label.setMinWidth(0);
            label.setWrapText(true);
            label.setTextAlignment(TextAlignment.CENTER);
        }
        VBox header = new VBox(6, status, hint, controls);
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: #eef1e0;");
        header.setPadding(new Insets(10, 10, 0, 10));
        setTop(header);
        setCenter(boardPane);
    }

    /**
     * Draws the original sprites and marks each snake at its head.
     * @param arena current match state
     * @param message instruction or outcome shown above the board
     */
    public void render(Arena arena, String message) {
        status.setText("Level 2: Arena   |   " + arena.getSurvivors() + " / " + arena.getParticipantCount() + " alive");
        int owner = arena.getMagnetOwner();
        String magnet = owner == 0 ? "   |   Magnet ready (M)" : owner > 0 ? "   |   Robot " + owner + " has M" : "";
        hint.setText(message + magnet);
        displayedArena = arena;
        redrawBoard();
    }

    static int viewportStart(int coordinate) {
        return coordinate - VISIBLE_CELLS / 2;
    }

    /**
     * Draws a pickup with its original coin sprite and an item marker.
     * @param gc drawing surface
     * @param cell pickup position
     * @param item the pickup to draw
     */
    private void drawItem(GraphicsContext gc, Point cell, ArenaItem item) {
        drawCoin(gc, itemIcons.get(item), cell);
        String marker = switch (item) {
            case DIAMOND -> "D";
        };
        drawMarker(gc, cell, marker, Color.web("#263527"));
    }

    /**
     * Picks a colour for an item from the original coin pack.
     * @param item pickup to show
     * @return the original image assigned to this pickup
     */
    private Image pickupIcon(ArenaItem item) {
        String name = switch (item) {
            case DIAMOND -> "goldcoin";
        };
        return "goldcoin".equals(name) ? goldCoin : loadCoin(name);
    }

    private void redrawBoard() {
        Arena arena = displayedArena;
        double scale = boardPane.getCellSize() / CELL;
        if (arena == null || scale == 0) {
            return;
        }
        GraphicsContext gc = board.getGraphicsContext2D();
        gc.setTransform(scale, 0, 0, scale, 0, 0);
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, VISIBLE_CELLS * CELL, VISIBLE_CELLS * CELL);
        Point focus = arena.getPlayerHead();
        int left = viewportStart(focus.x);
        int top = viewportStart(focus.y);
        gc.translate(-left * CELL, -top * CELL);
        int mapLeft = Math.max(0, left);
        int mapTop = Math.max(0, top);
        int mapRight = Math.min(Arena.SIZE, left + VISIBLE_CELLS);
        int mapBottom = Math.min(Arena.SIZE, top + VISIBLE_CELLS);
        gc.setFill(SnakeSprites.BOARD_COLOR);
        gc.fillRect(mapLeft * CELL, mapTop * CELL, (mapRight - mapLeft) * CELL, (mapBottom - mapTop) * CELL);
        for (Point coin : arena.getCoins()) {
            drawCoin(gc, redCoin, coin);
        }
        for (ArenaItem item : ArenaItem.values()) {
            Point cell = arena.getItemPosition(item);
            if (cell != null) {
                drawItem(gc, cell, item);
            }
        }
        Point magnetCell = arena.getMagnet();
        if (magnetCell != null) {
            drawCoin(gc, goldCoin, magnetCell);
            drawMarker(gc, magnetCell, "M", Color.web("#604686"));
        }
        for (int i = 0; i < arena.getParticipantCount(); i++) {
            List<Point> cells = arena.getCells(i);
            if (cells.isEmpty()) {
                continue;
            }
            snakeSprites.drawArenaSnake(gc, cells, CELL);
            Point head = cells.getLast();
            drawMarker(gc, head, i == 0 ? "P" : Integer.toString(i),
                    i == 0 ? PLAYER_MARKER : RIVAL_MARKER);
        }
    }

    /**
     * Loads a coin from the starter resource pack.
     * @param name resource name without its extension
     * @return the original coin image
     */
    private static Image loadCoin(String name) {
        return new Image("resources/views/res/" + name + ".png");
    }

    /**
     * Draws a coin at the same relative size as in Classic.
     * @param gc drawing surface
     * @param image coin sprite
     * @param cell map position
     */
    private void drawCoin(GraphicsContext gc, Image image, Point cell) {
        gc.drawImage(image, cell.x * CELL, cell.y * CELL, CELL * 0.85, CELL * 0.85);
    }

    /**
     * Adds a small identifier at the upper right of a sprite.
     * @param gc drawing surface
     * @param cell map position
     * @param text label identifying the snake or pickup
     * @param color background colour of the label
     */
    private void drawMarker(GraphicsContext gc, Point cell, String text, Color color) {
        double x = cell.x * CELL + CELL - 7;
        double y = cell.y * CELL + 6;
        gc.setFill(Color.WHITE);
        gc.fillOval(x - 6, y - 6, 12, 12);
        gc.setFill(color);
        gc.fillOval(x - 5, y - 5, 10, 10);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(8));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, x, y + 3);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
