package com.comp2042.view;

import com.comp2042.model.Arena;
import com.comp2042.model.ArenaMap;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.awt.Point;
import java.util.List;

/** Draws the arena and shows match progress without changing game state. */
public final class ArenaView extends BorderPane {
    private static final int CELL = 25;
    private static final int VISIBLE_CELLS = 21;
    private static final Color[] SNAKE_COLORS = {Color.web("#47bd9b"), Color.web("#f4a261"),
            Color.web("#a791e4"), Color.web("#ec6f87"), Color.web("#70aaf0")};
    private final Canvas board = new Canvas(VISIBLE_CELLS * CELL, VISIBLE_CELLS * CELL);
    private final Label status = new Label();
    private final Label hint = new Label();
    private final ComboBox<ArenaMap> maps = new ComboBox<>();
    private final BoardPane boardPane = new BoardPane(board, this::redrawBoard);
    private Arena displayedArena;

    /** Builds the board and the replay controls shown above it. */
    public ArenaView() {
        boardPane.setGridSize(VISIBLE_CELLS, VISIBLE_CELLS, CELL);
        setFocusTraversable(true);
        setStyle("-fx-background-color: #182333;");
        status.setTextFill(Color.WHITE);
        status.setFont(Font.font(19));
        hint.setTextFill(Color.web("#d9e1ec"));
        Label controls = new Label("Arrows: steer   |   M: magnet   |   P: pause   |   Tab: retry   |   Esc: menu");
        controls.setTextFill(Color.web("#d9e1ec"));
        maps.getItems().setAll(ArenaMap.values());
        maps.setValue(ArenaMap.OPEN_FIELD);
        maps.setAccessibleText("Arena map. Changing the map restarts the round.");
        for (Label label : List.of(status, hint, controls)) {
            label.setMinWidth(0);
            label.setWrapText(true);
            label.setTextAlignment(TextAlignment.CENTER);
        }
        VBox header = new VBox(6, status, maps, hint, controls);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(10, 10, 0, 10));
        setTop(header);
        setCenter(boardPane);
    }

    /** @return the selected layout */
    public ArenaMap getSelectedMap() {
        return maps.getValue();
    }

    /**
     * Registers the action that restarts the match on the selected map.
     * @param action reset callback supplied by the controller
     */
    public void onMapChange(Runnable action) {
        maps.setOnAction(event -> action.run());
    }

    /**
     * Draws coins and each survivor using a different color and numbered head.
     * @param arena current match state
     * @param message instruction or outcome shown above the board
     */
    public void render(Arena arena, String message) {
        status.setText("Arena   |   " + arena.getSurvivors() + " / " + arena.getParticipantCount() + " alive");
        int owner = arena.getMagnetOwner();
        String magnet = owner == 0 ? "   |   Magnet ready (M)" : owner > 0 ? "   |   Robot " + owner + " has M" : "";
        hint.setText(message + magnet);
        displayedArena = arena;
        redrawBoard();
    }

    static int viewportStart(int coordinate) {
        return coordinate - VISIBLE_CELLS / 2;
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
        for (int y = Math.max(0, top); y < Math.min(Arena.SIZE, top + VISIBLE_CELLS); y++) {
            for (int x = Math.max(0, left); x < Math.min(Arena.SIZE, left + VISIBLE_CELLS); x++) {
                gc.setFill((x + y) % 2 == 0 ? Color.web("#eef0e0") : Color.web("#dce1ca"));
                gc.fillRect(x * CELL, y * CELL, CELL, CELL);
            }
        }
        // Draw the world edge in world coordinates. A camera edge is not a wall.
        gc.setStroke(Color.web("#92543b"));
        gc.setLineWidth(4);
        gc.strokeRect(2, 2, Arena.SIZE * CELL - 4, Arena.SIZE * CELL - 4);
        gc.setFill(Color.web("#344052"));
        for (Point wall : arena.getWalls()) {
            gc.fillRect(wall.x * CELL, wall.y * CELL, CELL, CELL);
        }
        gc.setFill(Color.web("#b47500"));
        for (Point coin : arena.getCoins()) {
            gc.fillOval(coin.x * CELL + 5, coin.y * CELL + 5, CELL - 10, CELL - 10);
        }
        Point magnetCell = arena.getMagnet();
        if (magnetCell != null) {
            gc.setFill(Color.web("#4e3d92"));
            gc.fillRoundRect(magnetCell.x * CELL + 2, magnetCell.y * CELL + 2, CELL - 4, CELL - 4, 5, 5);
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font(12));
            gc.fillText("M", magnetCell.x * CELL + 5, magnetCell.y * CELL + 13);
        }
        for (int i = 0; i < arena.getParticipantCount(); i++) {
            List<Point> cells = arena.getCells(i);
            if (cells.isEmpty()) {
                continue;
            }
            gc.setFill(SNAKE_COLORS[i]);
            for (Point cell : cells) {
                gc.fillRoundRect(cell.x * CELL + 1, cell.y * CELL + 1, CELL - 2, CELL - 2, 6, 6);
            }
            Point head = cells.getLast();
            gc.setFill(Color.web("#17252d"));
            gc.setFont(Font.font(12));
            gc.fillText(i == 0 ? "P" : Integer.toString(i), head.x * CELL + 4, head.y * CELL + 13);
        }
    }
}
