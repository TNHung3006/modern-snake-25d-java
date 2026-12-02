package com.snake25d.engine;

import java.awt.Color;

public final class Particle {
    public double x;
    public double y;
    public double vx;
    public double vy;
    public double size;
    public double life;
    public double maxLife;
    public Color color;

    public Particle(double x, double y, double vx, double vy, double size, double maxLife, Color color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.size = size;
        this.life = maxLife;
        this.maxLife = maxLife;
        this.color = color;
    }

    public double normalizedLife() {
        return maxLife <= 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, life / maxLife));
    }
}
