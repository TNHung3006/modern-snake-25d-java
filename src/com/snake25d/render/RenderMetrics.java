package com.snake25d.render;

import com.snake25d.map.GameMap;

public final class RenderMetrics {
    public static final int CANVAS_WIDTH = 1040;
    public static final int CANVAS_HEIGHT = 760;
    public static final int HUD_HEIGHT = 64;
    private static final int BOARD_MARGIN_X = 48;
    private static final int BOARD_MARGIN_TOP = 20;
    private static final int BOARD_MARGIN_BOTTOM = 32;

    private final int gridWidth;
    private final int gridHeight;
    private final int tileSize;
    private final int boardPixelWidth;
    private final int boardPixelHeight;
    private final int boardX;
    private final int boardY;

    public RenderMetrics(GameMap map) {
        this.gridWidth = map.width();
        this.gridHeight = map.height();
        int availW = CANVAS_WIDTH - BOARD_MARGIN_X * 2;
        int availH = CANVAS_HEIGHT - HUD_HEIGHT - BOARD_MARGIN_TOP - BOARD_MARGIN_BOTTOM;
        int maxTile = Math.min(availW / gridWidth, availH / gridHeight);
        this.tileSize = Math.max(16, Math.min(44, maxTile));
        this.boardPixelWidth = this.tileSize * gridWidth;
        this.boardPixelHeight = this.tileSize * gridHeight;
        this.boardX = (CANVAS_WIDTH - this.boardPixelWidth) / 2;
        this.boardY = HUD_HEIGHT + BOARD_MARGIN_TOP + (availH - this.boardPixelHeight) / 2;
    }

    public int gridWidth() {
        return gridWidth;
    }

    public int gridHeight() {
        return gridHeight;
    }

    public int tileSize() {
        return tileSize;
    }

    public int boardPixelWidth() {
        return boardPixelWidth;
    }

    public int boardPixelHeight() {
        return boardPixelHeight;
    }

    public int boardX() {
        return boardX;
    }

    public int boardY() {
        return boardY;
    }

    public double gridToPixelX(double gridX) {
        return boardX + gridX * tileSize;
    }

    public double gridToPixelY(double gridY) {
        return boardY + gridY * tileSize;
    }

    public double gridToCenterX(double gridX) {
        return boardX + (gridX + 0.5) * tileSize;
    }

    public double gridToCenterY(double gridY) {
        return boardY + (gridY + 0.5) * tileSize;
    }
}
