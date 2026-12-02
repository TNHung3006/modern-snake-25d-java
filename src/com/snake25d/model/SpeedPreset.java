package com.snake25d.model;

public enum SpeedPreset {
    RELAXED("Thư giãn", 5.5, 8.0),
    STANDARD("Tiêu chuẩn", 7.5, 11.0),
    CHALLENGE("Thử thách", 10.0, 14.5);

    private final String displayName;
    private final double baseCellsPerSecond;
    private final double maxCellsPerSecond;

    SpeedPreset(String displayName, double baseCellsPerSecond, double maxCellsPerSecond) {
        this.displayName = displayName;
        this.baseCellsPerSecond = baseCellsPerSecond;
        this.maxCellsPerSecond = maxCellsPerSecond;
    }

    public String displayName() {
        return displayName;
    }

    public double baseCellsPerSecond() {
        return baseCellsPerSecond;
    }

    public double maxCellsPerSecond() {
        return maxCellsPerSecond;
    }

    public double effectiveCellsPerSecond(int regularFoodsEaten) {
        int steps = Math.max(0, regularFoodsEaten) / 2;
        return Math.min(maxCellsPerSecond, baseCellsPerSecond + steps * 0.15);
    }
}
