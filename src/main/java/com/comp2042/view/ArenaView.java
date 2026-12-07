package com.comp2042.view;

import com.comp2042.model.Arena;
import com.comp2042.model.ArenaItem;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.awt.Point;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Draws the arena and shows match progress without changing game state. */
public final class ArenaView extends BorderPane {
    private static final int CELL = 25;
    private static final int VISIBLE_CELLS = Arena.VIEW_SIZE;
    private static final int ITEM_ICON_SIZE = CELL - 2;
    private static final Color LABEL_COLOR = Color.web("#263527");
    private static final String HUD_FONT = "SF Pixelate";
    private static final Color PLAYER_MARKER = Color.web("#2b6490");
    private static final Color RIVAL_MARKER = Color.web("#a52828");
    private static final Color SCOUT_BADGE = Color.web("#23485f");
    private static final double SCOUT_RADIUS = CELL * 1.7;
    private static final double SCOUT_SPACING = 32;
    private static final LinearGradient HELMET_GLASS = new LinearGradient(0, 0, 1, 1, true,
            CycleMethod.NO_CYCLE, new Stop(0, Color.rgb(212, 251, 255, 0.68)),
            new Stop(0.48, Color.rgb(165, 227, 245, 0.12)),
            new Stop(1, Color.rgb(55, 167, 204, 0.47)));
    private final SnakeSprites snakeSprites = new SnakeSprites();
    private final Image redCoin = loadCoin("redcoin");
    private final Image magnetIcon = loadPickup("magnet");
    private final Canvas board = new Canvas(VISIBLE_CELLS * CELL, VISIBLE_CELLS * CELL);
    private final Label status = new Label();
    private final Label hint = new Label();
    private final Label resultLabel = new Label();
    private final BoardPane boardPane = new BoardPane(board, this::redrawBoard);
    private final Map<ArenaItem, Image> itemIcons = new EnumMap<>(ArenaItem.class);
    private final List<SnakeMotion> motions = new ArrayList<>();
    private final Font markerFont = Font.font(8);
    private final Font scoutFont = Font.font(HUD_FONT, 12);
    private final AnimationTimer movement = new AnimationTimer() {
        /**
         * Paints a transition on a JavaFX frame until all snakes reach their cells.
         * @param now timestamp supplied by the JavaFX animation clock
         */
        @Override
        public void handle(long now) {
            if (movementInProgress()) {
                redrawBoard();
            } else {
                finishMovement();
            }
        }
    };
    private Arena displayedArena;
    private Map<Integer, Point> scoutTargets = Map.of();

    /** Builds the board and the replay controls shown above it. */
    public ArenaView() {
        boardPane.setGridSize(VISIBLE_CELLS, VISIBLE_CELLS, CELL);
        resultLabel.setId("arena-result");
        resultLabel.setFont(Font.font("SF Pixelate Shaded", 42));
        resultLabel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        resultLabel.setMouseTransparent(true);
        resultLabel.setVisible(false);
        boardPane.getChildren().add(resultLabel);
        setFocusTraversable(true);
        setStyle("-fx-background-color: white;");
        status.setTextFill(Color.web("#263527"));
        status.setFont(Font.font(HUD_FONT, 19));
        hint.setTextFill(LABEL_COLOR);
        hint.setFont(Font.font(HUD_FONT, 13));
        Label controls = new Label("Arrows/WASD: steer   |   P: pause   |   Tab: retry   |   Esc: menu");
        controls.setTextFill(LABEL_COLOR);
        controls.setFont(Font.font(HUD_FONT, 13));
        for (Label label : List.of(status, hint, controls)) {
            label.setMinWidth(0);
            label.setWrapText(true);
            label.setTextAlignment(TextAlignment.CENTER);
        }
        VBox header = new VBox(6, status, hint, createItemLegend(), controls);
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: #eef1e0;");
        header.setPadding(new Insets(10, 10, 0, 10));
        setTop(header);
        setCenter(boardPane);
    }

    /**
     * Builds the legend from the same images used on the board.
     * @return panel of pickup images and labels
     */
    private FlowPane createItemLegend() {
        FlowPane legend = new FlowPane(12, 4);
        legend.setId("arena-item-legend");
        legend.setAlignment(Pos.CENTER);
        legend.setMinWidth(0);
        legend.setPrefWrapLength(345);
        legend.getChildren().add(legendLabel("Magnet", magnetIcon));
        for (ArenaItem item : ArenaItem.values()) {
            Image icon = loadPickup(item.name().toLowerCase(Locale.ROOT));
            itemIcons.put(item, icon);
            legend.getChildren().add(legendLabel(switch (item) {
                case DIAMOND -> "Diamond +2";
                case HELMET -> "Helmet";
                case BOOTS -> "Boots";
                case SCOUT_STONE -> "Scout stone";
            }, icon));
        }
        return legend;
    }

    /**
     * Pairs a pickup's board icon with its English name.
     * @param name text displayed next to the image
     * @param icon pickup image shared with the board
     * @return styled legend label
     */
    private Label legendLabel(String name, Image icon) {
        ImageView graphic = new ImageView(icon);
        graphic.setFitWidth(20);
        graphic.setFitHeight(20);
        Label label = new Label(name, graphic);
        label.setTextFill(LABEL_COLOR);
        label.setFont(Font.font(HUD_FONT, 13));
        return label;
    }

    /**
     * Draws the original sprites and marks each snake at its head.
     * @param arena current match state
     * @param message instruction or outcome shown above the board
     */
    public void render(Arena arena, String message) {
        status.setText("Level 2: Arena   |   " + arena.getSurvivors() + " / " + arena.getParticipantCount() + " alive");
        int owner = arena.getMagnetOwner();
        String magnet = owner == 0 ? "   |   Magnet active"
                : owner > 0 ? "   |   Robot " + owner + ": magnet active" : "";
        String helmet = arena.helmetActive(0) ? "   |   Helmet active" : "";
        String boots = arena.playerSpeedBoostActive() ? "   |   Speed boost active" : "";
        hint.setText(message + magnet + helmet + boots);
        scoutTargets = arena.scoutRivals(0);
        showResult(arena.getResult());
        updateDrawingPositions(arena);
    }

    /**
     * Shows the match outcome over the board and clears it for a new round.
     * @param result outcome relative to the player
     */
    private void showResult(Arena.Result result) {
        if (result == Arena.Result.PLAYING) {
            resultLabel.setVisible(false);
            return;
        }
        resultLabel.setText(switch (result) {
            case WON -> "WIN";
            case LOST -> "LOSE";
            case DRAW -> "DRAW";
            case PLAYING -> "";
        });
        String colour = switch (result) {
            case WON -> "#245838";
            case LOST -> "#a52828";
            case DRAW, PLAYING -> "#314659";
        };
        resultLabel.setStyle("-fx-background-color: #feffe4; -fx-background-radius: 9;"
                + "-fx-padding: 14 28; -fx-border-radius: 9; -fx-border-width: 2;"
                + "-fx-border-color: " + colour + "; -fx-text-fill: " + colour + ";");
        resultLabel.setVisible(true);
    }

    /**
     * Updates the shapes after a logic step and redraws while their transitions are active.
     * @param arena current match state
     */
    private void updateDrawingPositions(Arena arena) {
        boolean sameMatch = displayedArena == arena;
        displayedArena = arena;
        if (!sameMatch || arena.getResult() != Arena.Result.PLAYING) {
            finishMovement();
            return;
        }
        long now = System.nanoTime();
        for (int i = 0; i < motions.size(); i++) {
            motions.set(i, motions.get(i).updated(arena.getCells(i), now, arena.speedBoostActive(i)));
        }
        redrawBoard();
        if (movementInProgress()) {
            movement.start();
        }
    }

    /** Ends visual transitions at the committed cells when play stops or the match changes. */
    public void finishMovement() {
        movement.stop();
        motions.clear();
        if (displayedArena != null) {
            for (int i = 0; i < displayedArena.getParticipantCount(); i++) {
                motions.add(SnakeMotion.settled(displayedArena.getCells(i)));
            }
            redrawBoard();
        }
    }

    /**
     * Checks whether a snake is still moving between two drawing positions.
     * @return true while at least one transition needs another frame
     */
    private boolean movementInProgress() {
        long now = System.nanoTime();
        return motions.stream().anyMatch(motion -> motion.progress(now) < 1);
    }

    /**
     * Converts a world coordinate to the first visible cell on that axis.
     * @param coordinate player head coordinate
     * @return start of the centred view, possibly outside the board
     */
    static double viewportStart(double coordinate) {
        return coordinate - VISIBLE_CELLS / 2;
    }

    /**
     * Loads a dedicated Arena pickup sprite.
     * @param name resource name without its extension
     * @return the image shared by the board and legend
     */
    private static Image loadPickup(String name) {
        return new Image("resources/views/res/arena/" + name + ".png");
    }

    /** Draws the field, pickups and surviving snakes from the current centred view. */
    private void redrawBoard() {
        Arena arena = displayedArena;
        double scale = boardPane.getCellSize() / CELL;
        if (arena == null || motions.isEmpty() || scale == 0) {
            return;
        }
        GraphicsContext gc = board.getGraphicsContext2D();
        gc.setTransform(scale, 0, 0, scale, 0, 0);
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, VISIBLE_CELLS * CELL, VISIBLE_CELLS * CELL);
        long now = System.nanoTime();
        SnakeMotion player = motions.getFirst();
        Point playerHead = arena.getPlayerHead();
        Point2D focus = player.cells().isEmpty() ? new Point2D(playerHead.x, playerHead.y)
                : player.headPosition(player.progress(now));
        double left = viewportStart(focus.getX());
        double top = viewportStart(focus.getY());
        gc.translate(-left * CELL, -top * CELL);
        double mapLeft = Math.max(0, left);
        double mapTop = Math.max(0, top);
        double mapRight = Math.min(Arena.SIZE, left + VISIBLE_CELLS);
        double mapBottom = Math.min(Arena.SIZE, top + VISIBLE_CELLS);
        gc.setFill(SnakeSprites.BOARD_COLOR);
        gc.fillRect(mapLeft * CELL, mapTop * CELL, (mapRight - mapLeft) * CELL, (mapBottom - mapTop) * CELL);
        for (Point coin : arena.getCoins()) {
            drawCoin(gc, redCoin, coin);
        }
        for (ArenaItem item : ArenaItem.values()) {
            Point cell = arena.getItemPosition(item);
            if (cell != null) {
                drawPickup(gc, itemIcons.get(item), cell);
            }
        }
        Point magnetCell = arena.getMagnet();
        if (magnetCell != null) {
            drawPickup(gc, magnetIcon, magnetCell);
        }
        Point2D[] heads = new Point2D[motions.size()];
        for (int i = 0; i < motions.size(); i++) {
            SnakeMotion motion = motions.get(i);
            if (motion.cells().isEmpty()) {
                continue;
            }
            double fraction = motion.progress(now);
            Point2D offset = motion.offset(fraction);
            gc.save();
            gc.translate(offset.getX() * CELL, offset.getY() * CELL);
            snakeSprites.drawArenaSnake(gc, motion.cells(), CELL);
            gc.restore();
            heads[i] = motion.headPosition(fraction);
        }
        // Paint head overlays above every sprite, with the player's marker last.
        for (int i = heads.length - 1; i >= 0; i--) {
            Point2D head = heads[i];
            if (head == null) {
                continue;
            }
            if (arena.helmetActive(i)) {
                drawHelmet(gc, head);
            }
            drawMarker(gc, head, i == 0 ? "P" : Integer.toString(i),
                    i == 0 ? PLAYER_MARKER : RIVAL_MARKER);
        }
        drawScoutArrows(gc, playerHead, heads);
    }

    /**
     * Draws off-screen rival arrows around the player's head at their rendered bearings.
     * @param gc drawing surface
     * @param playerCell current grid cell of the player's head
     * @param heads animated head positions in participant order
     */
    private void drawScoutArrows(GraphicsContext gc, Point playerCell, Point2D[] heads) {
        if (scoutTargets.isEmpty() || heads[0] == null) {
            return;
        }
        Point2D player = heads[0];
        Point2D center = player.add(0.5, 0.5).multiply(CELL);
        List<Point2D> placed = new ArrayList<>();
        for (var target : scoutTargets.entrySet()) {
            Point2D rival = heads[target.getKey()];
            if (rival == null || rival.equals(player)) {
                continue;
            }
            Point2D direction = rival.subtract(player).normalize();
            Point2D anchor = scoutArrowAnchor(center, direction, placed);
            placed.add(anchor);
            int distance = Arena.scoutDistance(playerCell, target.getValue());
            drawScoutArrow(gc, anchor, direction, distance);
        }
    }

    /**
     * Finds an arrow position on its bearing, moving outward if another arrow is too close.
     * @param center player head centre in drawing coordinates
     * @param direction unit vector pointing toward the rival
     * @param placed anchor positions used by earlier arrows
     * @return arrow anchor near the player
     */
    static Point2D scoutArrowAnchor(Point2D center, Point2D direction, List<Point2D> placed) {
        double radius = SCOUT_RADIUS;
        Point2D anchor = center.add(direction.multiply(radius));
        while (nearAnotherArrow(anchor, placed)) {
            radius += SCOUT_SPACING;
            anchor = center.add(direction.multiply(radius));
        }
        return anchor;
    }

    /**
     * Checks whether an arrow and its distance badge have enough room.
     * @param anchor position being considered
     * @param placed arrow positions already in use
     * @return whether the position is too close to another arrow
     */
    private static boolean nearAnotherArrow(Point2D anchor, List<Point2D> placed) {
        for (Point2D other : placed) {
            if (anchor.distance(other) < SCOUT_SPACING - 1) {
                return true;
            }
        }
        return false;
    }

    /**
     * Draws a directional arrow and a horizontal distance badge below it.
     * @param gc drawing surface
     * @param anchor arrow position in world pixels
     * @param direction unit vector pointing toward the rival
     * @param distance greater of the horizontal and vertical gaps in cells
     */
    private void drawScoutArrow(GraphicsContext gc, Point2D anchor, Point2D direction, int distance) {
        gc.save();
        gc.translate(anchor.getX(), anchor.getY());
        gc.save();
        gc.rotate(Math.toDegrees(Math.atan2(direction.getY(), direction.getX())));
        gc.setFill(SCOUT_BADGE);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5);
        double[] xs = {-7, 9, -7, -4};
        double[] ys = {-6, 0, 6, 0};
        gc.fillPolygon(xs, ys, xs.length);
        gc.strokePolygon(xs, ys, xs.length);
        gc.restore();

        gc.setFill(SCOUT_BADGE);
        gc.fillRoundRect(-12, 7, 24, 15, 6, 6);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1);
        gc.strokeRoundRect(-12, 7, 24, 15, 6, 6);
        gc.setFill(Color.WHITE);
        gc.setFont(scoutFont);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(Integer.toString(distance), 0, 19);
        gc.restore();
    }

    /**
     * Centres a pickup sprite within its board cell.
     * @param gc drawing surface
     * @param icon pickup image
     * @param cell pickup position on the board
     */
    private void drawPickup(GraphicsContext gc, Image icon, Point cell) {
        double inset = (CELL - ITEM_ICON_SIZE) / 2.0;
        gc.drawImage(icon, cell.x * CELL + inset, cell.y * CELL + inset, ITEM_ICON_SIZE, ITEM_ICON_SIZE);
    }

    /**
     * Draws a glass dome over the original head sprite while the shield is active.
     * @param gc drawing surface
     * @param head shielded snake's head cell
     */
    private void drawHelmet(GraphicsContext gc, Point2D head) {
        double x = head.getX() * CELL;
        double y = head.getY() * CELL;
        gc.save();
        gc.setFill(HELMET_GLASS);
        gc.fillOval(x, y, CELL, CELL);
        gc.setStroke(Color.rgb(53, 131, 163, 0.86));
        gc.setLineWidth(1.4);
        gc.strokeOval(x + 1, y + 1, CELL - 2, CELL - 2);
        gc.setFill(Color.rgb(255, 255, 255, 0.92));
        gc.fillOval(x + 5, y + 4, 7, 3);
        gc.restore();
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
    private void drawMarker(GraphicsContext gc, Point2D cell, String text, Color color) {
        double x = cell.getX() * CELL + CELL - 7;
        double y = cell.getY() * CELL + 6;
        gc.setFill(Color.WHITE);
        gc.fillOval(x - 6, y - 6, 12, 12);
        gc.setFill(color);
        gc.fillOval(x - 5, y - 5, 10, 10);
        gc.setFill(Color.WHITE);
        gc.setFont(markerFont);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, x, y + 3);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
