package com.snake25d.engine;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public final class ParticleSystem {
    private static final int MAX_PARTICLES = 180;
    private final List<Particle> particles = new ArrayList<>();
    private final Random random;

    public ParticleSystem(Random random) {
        this.random = random;
    }

    public void emitBurst(double gridX, double gridY, Color color, int count, double speed) {
        for (int i = 0; i < count; i++) {
            if (particles.size() >= MAX_PARTICLES) {
                particles.remove(0);
            }
            double angle = random.nextDouble() * Math.PI * 2.0;
            double mag = speed * (0.4 + random.nextDouble() * 0.8);
            double vx = Math.cos(angle) * mag;
            double vy = Math.sin(angle) * mag;
            double size = 3.5 + random.nextDouble() * 4.5;
            double life = 0.28 + random.nextDouble() * 0.35;
            particles.add(new Particle(gridX, gridY, vx, vy, size, life, color));
        }
    }

    public void emitTrail(double gridX, double gridY, Color color) {
        if (particles.size() >= MAX_PARTICLES) {
            particles.remove(0);
        }
        double vx = (random.nextDouble() - 0.5) * 0.9;
        double vy = (random.nextDouble() - 0.5) * 0.9;
        double size = 2.5 + random.nextDouble() * 3.0;
        double life = 0.22 + random.nextDouble() * 0.18;
        particles.add(new Particle(gridX, gridY, vx, vy, size, life, color));
    }

    public void update(double dtSeconds) {
        if (dtSeconds <= 0.0) {
            return;
        }
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.life -= dtSeconds;
            if (p.life <= 0.0) {
                it.remove();
            } else {
                p.x += p.vx * dtSeconds;
                p.y += p.vy * dtSeconds;
                p.vx *= 0.92;
                p.vy *= 0.92;
            }
        }
    }

    public List<Particle> particles() {
        return Collections.unmodifiableList(particles);
    }

    public void clear() {
        particles.clear();
    }
}
