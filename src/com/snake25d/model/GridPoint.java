package com.snake25d.model;

public record GridPoint(int x, int y) {
    public GridPoint translate(Direction dir) {
        return new GridPoint(x + dir.dx(), y + dir.dy());
    }

    public int manhattanDistance(GridPoint other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }
}
