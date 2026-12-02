package com.snake25d.render;

import com.snake25d.engine.GameEngine;
import com.snake25d.engine.Particle;
import com.snake25d.map.MapRegistry;
import com.snake25d.model.GameStatus;
import com.snake25d.model.SpeedPreset;
import com.snake25d.storage.HighScoreStore;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;

public final class GameRenderer {
    private final TerrainRenderer terrainRenderer = new TerrainRenderer();
    private final SnakeRenderer snakeRenderer = new SnakeRenderer();
    private final FoodRenderer foodRenderer = new FoodRenderer();
    private final OverlayRenderer overlayRenderer = new OverlayRenderer(terrainRenderer);

    public void renderFrame(
            Graphics2D g,
            int panelWidth,
            int panelHeight,
            GameEngine engine,
            HighScoreStore scores,
            boolean muted,
            int selectedMapIndex,
            SpeedPreset selectedSpeed,
            boolean isNewRecord,
            double animTimeSeconds,
            UiLayoutCapture layoutOut
    ) {
        if (panelWidth <= 0 || panelHeight <= 0) {
            return;
        }
        layoutOut.reset();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Fill outer letterbox background
        g.setColor(new Color(8, 12, 22));
        g.fillRect(0, 0, panelWidth, panelHeight);

        double scale = Math.min(
                (double) panelWidth / RenderMetrics.CANVAS_WIDTH,
                (double) panelHeight / RenderMetrics.CANVAS_HEIGHT
        );
        double offsetX = (panelWidth - RenderMetrics.CANVAS_WIDTH * scale) / 2.0;
        double offsetY = (panelHeight - RenderMetrics.CANVAS_HEIGHT * scale) / 2.0;

        AffineTransform oldTx = g.getTransform();
        g.translate(offsetX, offsetY);
        g.scale(scale, scale);

        RenderMetrics metrics = new RenderMetrics(engine.map());

        if (engine.status() == GameStatus.MENU) {
            overlayRenderer.renderMenu(
                    g, metrics,
                    MapRegistry.allMaps(),
                    selectedMapIndex,
                    selectedSpeed,
                    scores,
                    layoutOut.mutableMapCards(),
                    layoutOut.mutableSpeedButtons(),
                    layoutOut.playButton()
            );
        } else {
            // Backdrop themed to current map
            Color base = engine.map().theme().backdrop();
            g.setPaint(new GradientPaint(0, 0, TerrainRenderer.brighter(base, 1.15),
                    RenderMetrics.CANVAS_WIDTH, RenderMetrics.CANVAS_HEIGHT, TerrainRenderer.darker(base, 0.72)));
            g.fillRect(0, 0, RenderMetrics.CANVAS_WIDTH, RenderMetrics.CANVAS_HEIGHT);

            terrainRenderer.renderBoard(g, metrics, engine.map(), animTimeSeconds);
            foodRenderer.render(g, metrics, engine.regularFood(), engine.bonusFood(), animTimeSeconds);
            snakeRenderer.render(g, metrics, engine.map(), engine.snake(), engine.regularFood(),
                    engine.interpolationAlpha(), animTimeSeconds);
            renderParticles(g, metrics, engine);

            int bestScore = scores.getBestScore(engine.map().id());
            overlayRenderer.renderHud(g, metrics, engine, bestScore, muted,
                    layoutOut.muteButton(), layoutOut.pauseButton());

            if (engine.status() == GameStatus.PAUSED
                    || engine.status() == GameStatus.GAME_OVER
                    || engine.status() == GameStatus.VICTORY) {
                overlayRenderer.renderEndOrPauseOverlay(
                        g, metrics,
                        engine.status(),
                        engine.score(),
                        bestScore,
                        isNewRecord,
                        layoutOut.overlayPrimaryButton(),
                        layoutOut.overlaySecondaryButton()
                );
            }
        }

        g.setTransform(oldTx);
    }

    private void renderParticles(Graphics2D g, RenderMetrics metrics, GameEngine engine) {
        for (Particle p : engine.particles().particles()) {
            double life = p.normalizedLife();
            if (life <= 0.0) {
                continue;
            }
            double px = metrics.gridToPixelX(p.x);
            double py = metrics.gridToPixelY(p.y);
            double r = p.size * (0.4 + 0.6 * life);
            g.setColor(TerrainRenderer.withAlpha(p.color, (int) (220 * life)));
            g.fill(new Ellipse2D.Double(px - r / 2.0, py - r / 2.0, r, r));
        }
    }
}
