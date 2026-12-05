package com.comp2042.view;

import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;

/** Fits a canvas to the available space while keeping grid cells square. */
final class BoardPane extends StackPane {
    private static final double PADDING = 14;
    private final Canvas canvas;
    private final Runnable redraw;
    private int columns;
    private int rows;

    BoardPane(Canvas canvas, Runnable redraw) {
        this.canvas = canvas;
        this.redraw = redraw;
        setPadding(new Insets(PADDING));
        setMinSize(0, 0);
        canvas.setManaged(false);
        getChildren().add(canvas);
    }

    void setGridSize(int columns, int rows, double preferredCellSize) {
        this.columns = columns;
        this.rows = rows;
        setPrefSize(columns * preferredCellSize + 2 * PADDING, rows * preferredCellSize + 2 * PADDING);
        requestLayout();
    }

    double getCellSize() {
        return canvas.getWidth() / columns;
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        double availableWidth = getWidth() - 2 * PADDING;
        double availableHeight = getHeight() - 2 * PADDING;
        double cellSize = fitCellSize(availableWidth, availableHeight, columns, rows);
        double width = cellSize * columns;
        double height = cellSize * rows;
        canvas.relocate((getWidth() - width) / 2, (getHeight() - height) / 2);
        if (canvas.getWidth() != width || canvas.getHeight() != height) {
            canvas.setWidth(width);
            canvas.setHeight(height);
            redraw.run();
        }
    }

    static double fitCellSize(double width, double height, int columns, int rows) {
        return Math.max(0, Math.min(width / columns, height / rows));
    }
}
