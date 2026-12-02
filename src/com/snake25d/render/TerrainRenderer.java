package com.snake25d.render;

import com.snake25d.map.GameMap;
import com.snake25d.map.MapTheme;
import com.snake25d.model.GridPoint;
import com.snake25d.model.TileType;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public final class TerrainRenderer {
    public void renderBoard(Graphics2D g, RenderMetrics metrics, GameMap map, double animTimeSeconds) {
        MapTheme theme = map.theme();
        int bx = metrics.boardX();
        int by = metrics.boardY();
        int bw = metrics.boardPixelWidth();
        int bh = metrics.boardPixelHeight();
        int tile = metrics.tileSize();
        int slabDepth = 14;
        int framePad = 8;

        // Multi-layered soft drop shadow under the 2.5D board slab
        for (int i = 4; i >= 1; i--) {
            int spread = i * 5;
            g.setColor(new Color(0, 0, 0, 26));
            g.fill(new RoundRectangle2D.Double(
                    bx - framePad - spread / 2.0,
                    by - framePad + slabDepth + spread / 2.0,
                    bw + framePad * 2 + spread,
                    bh + framePad * 2 + spread / 2.0,
                    22, 22
            ));
        }

        // Extruded front lip of the board slab (2.5D thickness)
        g.setColor(darker(theme.boardFrame(), 0.58));
        g.fill(new RoundRectangle2D.Double(
                bx - framePad, by - framePad + slabDepth,
                bw + framePad * 2, bh + framePad * 2,
                18, 18
        ));

        // Top bezel frame
        g.setPaint(new GradientPaint(bx, by - framePad, brighter(theme.boardFrame(), 1.25),
                bx, by + bh + framePad, darker(theme.boardFrame(), 0.8)));
        g.fill(new RoundRectangle2D.Double(
                bx - framePad, by - framePad,
                bw + framePad * 2, bh + framePad * 2,
                18, 18
        ));

        // Subtle inner glow rim (dashed hint for wrap-around map, solid bevel for closed maps)
        if (map.wrapAround()) {
            g.setColor(withAlpha(theme.accent(), 140));
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{8f, 8f}, (float) (animTimeSeconds * 18.0)));
            g.draw(new RoundRectangle2D.Double(bx - 3, by - 3, bw + 6, bh + 6, 10, 10));
            g.setStroke(new BasicStroke(1f));
        } else {
            g.setColor(withAlpha(Color.WHITE, 45));
            g.draw(new RoundRectangle2D.Double(bx - framePad + 1, by - framePad + 1, bw + framePad * 2 - 2, bh + framePad * 2 - 2, 17, 17));
        }

        // Pass 1: Floor tiles & special walkable surfaces
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                int px = bx + x * tile;
                int py = by + y * tile;
                TileType type = map.tileAt(new GridPoint(x, y));

                Color baseFloor = ((x + y) % 2 == 0) ? theme.floorLight() : theme.floorDark();
                g.setColor(baseFloor);
                g.fillRect(px, py, tile, tile);

                if (type == TileType.ICE) {
                    drawIceTile(g, px, py, tile, animTimeSeconds, x + y);
                } else if (type == TileType.SAND) {
                    drawSandTile(g, px, py, tile, x, y);
                } else if (type == TileType.PORTAL) {
                    drawPortalTile(g, px, py, tile, theme.accent(), animTimeSeconds);
                }
            }
        }

        // Pass 2: Cast directional shadows from walls onto floor
        int wallLift = Math.max(6, tile / 4);
        g.setColor(new Color(0, 0, 0, 62));
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                if (map.tileAt(new GridPoint(x, y)) == TileType.WALL) {
                    int px = bx + x * tile;
                    int py = by + y * tile;
                    g.fillRoundRect(px + 5, py + 7, tile, tile, 7, 7);
                }
            }
        }

        // Pass 3: Extruded 2.5D wall blocks (back-to-front by row y)
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                if (map.tileAt(new GridPoint(x, y)) == TileType.WALL) {
                    drawWallBlock25D(g, bx + x * tile, by + y * tile, tile, wallLift, theme);
                }
            }
        }
    }

    public void renderMiniPreview(Graphics2D g, GameMap map, Rectangle bounds) {
        MapTheme theme = map.theme();
        g.setColor(theme.boardFrame());
        g.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 10, 10);

        int pad = 4;
        double cw = (bounds.width - pad * 2.0) / map.width();
        double ch = (bounds.height - pad * 2.0) / map.height();

        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                int rx = (int) Math.floor(bounds.x + pad + x * cw);
                int ry = (int) Math.floor(bounds.y + pad + y * ch);
                int rw = (int) Math.ceil(cw);
                int rh = (int) Math.ceil(ch);

                TileType type = map.tileAt(new GridPoint(x, y));
                Color c = switch (type) {
                    case FLOOR -> ((x + y) % 2 == 0) ? theme.floorLight() : theme.floorDark();
                    case WALL -> theme.wallTop();
                    case ICE -> new Color(125, 211, 252);
                    case SAND -> new Color(245, 176, 92);
                    case PORTAL -> theme.accent();
                };
                g.setColor(c);
                g.fillRect(rx, ry, rw, rh);
            }
        }

        // Mini snake indicator
        g.setColor(theme.snakeHead());
        for (GridPoint seg : map.spawnSegments()) {
            int rx = (int) Math.floor(bounds.x + pad + seg.x() * cw);
            int ry = (int) Math.floor(bounds.y + pad + seg.y() * ch);
            g.fillRoundRect(rx, ry, Math.max(3, (int) Math.ceil(cw)), Math.max(3, (int) Math.ceil(ch)), 3, 3);
        }
    }

    private void drawIceTile(Graphics2D g, int px, int py, int tile, double animTime, int phase) {
        g.setPaint(new GradientPaint(px, py, new Color(103, 216, 250, 175),
                px + tile, py + tile, new Color(34, 155, 218, 195)));
        g.fillRect(px + 1, py + 1, tile - 2, tile - 2);

        // Diagonal glossy sheen
        double pulse = 0.55 + 0.45 * Math.sin(animTime * 2.4 + phase * 0.5);
        g.setColor(new Color(224, 248, 255, (int) (70 + 60 * pulse)));
        g.drawLine(px + 5, py + tile - 8, px + tile - 8, py + 5);
        g.drawLine(px + 11, py + tile - 5, px + tile - 5, py + 11);

        g.setColor(new Color(186, 236, 255, 110));
        g.drawRect(px + 1, py + 1, tile - 3, tile - 3);
    }

    private void drawSandTile(Graphics2D g, int px, int py, int tile, int gx, int gy) {
        g.setPaint(new GradientPaint(px, py, new Color(217, 156, 78, 185),
                px, py + tile, new Color(180, 118, 52, 200)));
        g.fillRect(px + 1, py + 1, tile - 2, tile - 2);

        // Subtle sculpted desert ripple arcs
        g.setColor(new Color(252, 218, 158, 85));
        int waveOffset = ((gx + gy) % 2) * 3;
        g.drawArc(px + 4, py + tile / 3 + waveOffset - 2, tile / 2, 6, 15, 150);
        g.drawArc(px + tile / 2 - 2, py + (tile * 2) / 3 - waveOffset, tile / 2, 6, 195, 150);
    }

    private void drawPortalTile(Graphics2D g, int px, int py, int tile, Color accent, double animTime) {
        double cx = px + tile / 2.0;
        double cy = py + tile / 2.0;
        double pulse = 1.0 + 0.08 * Math.sin(animTime * 5.0);

        // Outer ambient glow
        double outerR = tile * 0.48 * pulse;
        g.setColor(withAlpha(accent, 70));
        g.fill(new Ellipse2D.Double(cx - outerR, cy - outerR, outerR * 2, outerR * 2));

        // Rotating energy arcs
        double ringR = tile * 0.36;
        g.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(brighter(accent, 1.35));
        double angleDeg = (animTime * 150.0) % 360.0;
        g.draw(new Arc2D.Double(cx - ringR, cy - ringR, ringR * 2, ringR * 2, angleDeg, 120, Arc2D.OPEN));
        g.draw(new Arc2D.Double(cx - ringR, cy - ringR, ringR * 2, ringR * 2, angleDeg + 180, 120, Arc2D.OPEN));

        // Inner swirling cyan core
        double coreR = tile * 0.21;
        g.setColor(new Color(56, 189, 248, 220));
        g.fill(new Ellipse2D.Double(cx - coreR, cy - coreR, coreR * 2, coreR * 2));
        double dotR = tile * 0.09;
        g.setColor(new Color(255, 255, 255, 235));
        g.fill(new Ellipse2D.Double(cx - dotR, cy - dotR, dotR * 2, dotR * 2));
        g.setStroke(new BasicStroke(1f));
    }

    private void drawWallBlock25D(Graphics2D g, int px, int py, int tile, int lift, MapTheme theme) {
        int inset = 1;
        int w = tile - inset * 2;
        int h = tile - inset * 2;
        int x = px + inset;
        int y = py + inset;

        // Extruded vertical side face
        g.setPaint(new GradientPaint(x, y, theme.wallSide(), x, y + h, darker(theme.wallSide(), 0.72)));
        g.fillRoundRect(x, y, w, h, 6, 6);

        // Lifted top face
        int topY = y - lift;
        g.setPaint(new GradientPaint(x, topY, brighter(theme.wallTop(), 1.15), x + w, topY + h, theme.wallTop()));
        g.fillRoundRect(x, topY, w, h - 2, 6, 6);

        // Crisp specular top-left bevel highlight
        g.setColor(withAlpha(Color.WHITE, 95));
        g.drawRoundRect(x, topY, w - 1, h - 3, 6, 6);
    }

    static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    static Color brighter(Color c, double factor) {
        return new Color(
                Math.min(255, (int) (c.getRed() * factor)),
                Math.min(255, (int) (c.getGreen() * factor)),
                Math.min(255, (int) (c.getBlue() * factor)),
                c.getAlpha()
        );
    }

    static Color darker(Color c, double factor) {
        return new Color(
                Math.max(0, (int) (c.getRed() * factor)),
                Math.max(0, (int) (c.getGreen() * factor)),
                Math.max(0, (int) (c.getBlue() * factor)),
                c.getAlpha()
        );
    }
}
