package com.snake25d.model;

public final class Food {
    public enum Kind {
        REGULAR,
        BONUS
    }

    private final GridPoint position;
    private final Kind kind;
    private final double maxSeconds;
    private double remainingSeconds;

    public Food(GridPoint position, Kind kind, double remainingSeconds) {
        this.position = position;
        this.kind = kind;
        this.maxSeconds = kind == Kind.BONUS ? Math.max(0.0, remainingSeconds) : 0.0;
        this.remainingSeconds = this.maxSeconds;
    }

    public GridPoint position() {
        return position;
    }

    public Kind kind() {
        return kind;
    }

    public double remainingSeconds() {
        return remainingSeconds;
    }

    public double maxSeconds() {
        return maxSeconds;
    }

    public boolean isBonus() {
        return kind == Kind.BONUS;
    }

    public void tickTimer(double dtSeconds) {
        if (kind == Kind.BONUS && dtSeconds > 0.0) {
            remainingSeconds = Math.max(0.0, remainingSeconds - dtSeconds);
        }
    }

    public boolean isExpired() {
        return kind == Kind.BONUS && remainingSeconds <= 0.0;
    }
}
