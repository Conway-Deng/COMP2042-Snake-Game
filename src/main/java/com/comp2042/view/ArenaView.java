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
    private static final int CELL = 17;
    private static final Color[] SNAKE_COLORS = {Color.web("#47bd9b"), Color.web("#f4a261"),
            Color.web("#a791e4"), Color.web("#ec6f87"), Color.web("#70aaf0")};
    private final Canvas board = new Canvas(Arena.SIZE * CELL, Arena.SIZE * CELL);
    private final Label status = new Label();
    private final Label hint = new Label();
    private final ComboBox<ArenaMap> maps = new ComboBox<>();
    private final BoardPane boardPane = new BoardPane(board, this::redrawBoard);
    private Arena displayedArena;

    /** Builds the board and the replay controls shown above it. */
    public ArenaView() {
        boardPane.setGridSize(Arena.SIZE, Arena.SIZE, CELL);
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

    private void redrawBoard() {
        Arena arena = displayedArena;
        double scale = boardPane.getCellSize() / CELL;
        if (arena == null || scale == 0) {
            return;
        }
        GraphicsContext gc = board.getGraphicsContext2D();
        gc.setTransform(scale, 0, 0, scale, 0, 0);
        for (int y = 0; y < Arena.SIZE; y++) {
            for (int x = 0; x < Arena.SIZE; x++) {
                gc.setFill((x + y) % 2 == 0 ? Color.web("#eef0e0") : Color.web("#dce1ca"));
                gc.fillRect(x * CELL, y * CELL, CELL, CELL);
            }
        }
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
