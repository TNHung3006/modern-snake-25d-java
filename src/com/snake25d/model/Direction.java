package com.snake25d.model;

public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int dx() {
        return dx;
    }

    public int dy() {
        return dy;
    }

    public boolean isOpposite(Direction other) {
        if (other == null) {
            return false;
        }
        return this.dx + other.dx == 0 && this.dy + other.dy == 0;
    }
}
