package com.snake25d.render;

import com.snake25d.model.Food;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

public final class FoodRenderer {
    public void render(Graphics2D g, RenderMetrics metrics, Food regularFood, Food bonusFood, double animTimeSeconds) {
        if (regularFood != null) {
            drawRegularFood(g, metrics, regularFood, animTimeSeconds);
        }
        if (bonusFood != null) {
            drawBonusFood(g, metrics, bonusFood, animTimeSeconds);
        }
    }

    private void drawRegularFood(Graphics2D g, RenderMetrics metrics, Food food, double animTime) {
        int tile = metrics.tileSize();
        double cx = metrics.gridToCenterX(food.position().x());
        double cy = metrics.gridToCenterY(food.position().y());
        double bob = Math.sin(animTime * 4.2) * (tile * 0.08);
        double radius = tile * 0.34;

        // Soft ambient ground shadow shrinking slightly as fruit floats higher
        double shadowScale = 1.0 - (bob / (tile * 0.35)) * 0.2;
        double sw = radius * 1.9 * shadowScale;
        double sh = radius * 0.85 * shadowScale;
        g.setColor(new Color(0, 0, 0, 80));
        g.fill(new Ellipse2D.Double(cx - sw / 2.0, cy + radius * 0.62, sw, sh));

        // Floating 3D glossy ruby orb
        double fy = cy - tile * 0.10 + bob;
        RadialGradientPaint paint = new RadialGradientPaint(
                (float) (cx - radius * 0.32), (float) (fy - radius * 0.32), (float) (radius * 1.35),
                new float[]{0.0f, 0.45f, 1.0f},
                new Color[]{new Color(254, 202, 202), new Color(239, 68, 68), new Color(153, 27, 27)}
        );
        g.setPaint(paint);
        g.fill(new Ellipse2D.Double(cx - radius, fy - radius, radius * 2, radius * 2));

        // Leaf accent
        g.setColor(new Color(74, 222, 128));
        g.fill(new Ellipse2D.Double(cx + 1, fy - radius - 3, radius * 0.72, radius * 0.38));

        // Crisp white specular dot
        g.setColor(new Color(255, 255, 255, 190));
        g.fill(new Ellipse2D.Double(cx - radius * 0.48, fy - radius * 0.55, radius * 0.38, radius * 0.28));
    }

    private void drawBonusFood(Graphics2D g, RenderMetrics metrics, Food bonus, double animTime) {
        int tile = metrics.tileSize();
        double cx = metrics.gridToCenterX(bonus.position().x());
        double cy = metrics.gridToCenterY(bonus.position().y());
        double bob = Math.sin(animTime * 6.0) * (tile * 0.10);
        double pulse = 1.0 + 0.08 * Math.sin(animTime * 8.0);
        double radius = tile * 0.37 * pulse;
        double fy = cy - tile * 0.12 + bob;

        // Golden aura on floor
        double auraR = tile * 0.52;
        g.setColor(new Color(250, 204, 21, 55));
        g.fill(new Ellipse2D.Double(cx - auraR, cy - auraR * 0.6 + 6, auraR * 2, auraR * 1.2));

        // Radial countdown ring around the bonus orb
        double ratio = bonus.maxSeconds() <= 0.0 ? 0.0 : bonus.remainingSeconds() / bonus.maxSeconds();
        double ringR = tile * 0.48;
        g.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(254, 240, 138, 220));
        g.draw(new Arc2D.Double(cx - ringR, fy - ringR, ringR * 2, ringR * 2, 90, 360.0 * ratio, Arc2D.OPEN));
        g.setStroke(new BasicStroke(1f));

        // 3D Golden sphere
        RadialGradientPaint paint = new RadialGradientPaint(
                (float) (cx - radius * 0.3), (float) (fy - radius * 0.3), (float) (radius * 1.4),
                new float[]{0.0f, 0.45f, 1.0f},
                new Color[]{new Color(254, 249, 195), new Color(250, 204, 21), new Color(180, 83, 9)}
        );
        g.setPaint(paint);
        g.fill(new Ellipse2D.Double(cx - radius, fy - radius, radius * 2, radius * 2));

        g.setColor(new Color(255, 255, 255, 220));
        g.fill(new Ellipse2D.Double(cx - radius * 0.45, fy - radius * 0.5, radius * 0.4, radius * 0.3));
    }
}
