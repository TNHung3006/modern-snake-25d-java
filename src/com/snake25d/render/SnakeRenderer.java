package com.snake25d.render;

import com.snake25d.map.GameMap;
import com.snake25d.map.MapTheme;
import com.snake25d.model.Direction;
import com.snake25d.model.Food;
import com.snake25d.model.GridPoint;
import com.snake25d.model.Snake;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public final class SnakeRenderer {
    public static List<List<Point2D.Double>> computeInterpolatedRuns(Snake snake, double alpha) {
        double clampedAlpha = Math.max(0.0, Math.min(1.0, alpha));
        List<GridPoint> curr = snake.segments();
        List<GridPoint> prev = snake.previousSegments();
        List<Point2D.Double> points = new ArrayList<>(curr.size());

        for (int i = 0; i < curr.size(); i++) {
            GridPoint c = curr.get(i);
            GridPoint p = i < prev.size() ? prev.get(i) : c;
            double stepDist = Math.hypot(c.x() - p.x(), c.y() - p.y());
            if (stepDist > 1.5) {
                points.add(new Point2D.Double(c.x(), c.y()));
            } else {
                double ix = p.x() + (c.x() - p.x()) * clampedAlpha;
                double iy = p.y() + (c.y() - p.y()) * clampedAlpha;
                points.add(new Point2D.Double(ix, iy));
            }
        }

        List<List<Point2D.Double>> runs = new ArrayList<>();
        if (points.isEmpty()) {
            return runs;
        }
        List<Point2D.Double> currentRun = new ArrayList<>();
        currentRun.add(points.get(0));
        for (int i = 1; i < points.size(); i++) {
            Point2D.Double a = points.get(i - 1);
            Point2D.Double b = points.get(i);
            if (Math.hypot(b.x - a.x, b.y - a.y) > 1.65) {
                runs.add(currentRun);
                currentRun = new ArrayList<>();
            }
            currentRun.add(b);
        }
        runs.add(currentRun);
        return runs;
    }

    public void render(
            Graphics2D g,
            RenderMetrics metrics,
            GameMap map,
            Snake snake,
            Food nearestFood,
            double alpha,
            double animTimeSeconds
    ) {
        if (snake == null || snake.length() == 0) {
            return;
        }

        MapTheme theme = map.theme();
        int tile = metrics.tileSize();
        List<List<Point2D.Double>> runs = computeInterpolatedRuns(snake, alpha);
        int totalSegments = snake.length();

        // Pass 1: Soft 2.5D ground drop shadow underneath every contiguous run
        g.setColor(new Color(0, 0, 0, 75));
        int segCursor = 0;
        for (List<Point2D.Double> run : runs) {
            for (int i = 0; i < run.size(); i++) {
                Point2D.Double p = run.get(i);
                double r = segmentRadius(segCursor + i, totalSegments, tile);
                double cx = metrics.gridToCenterX(p.x) + 3.0;
                double cy = metrics.gridToCenterY(p.y) + 6.5;
                g.fill(new Ellipse2D.Double(cx - r, cy - r * 0.85, r * 2, r * 1.7));
            }
            if (run.size() >= 2) {
                for (int i = 0; i < run.size() - 1; i++) {
                    Point2D.Double a = run.get(i);
                    Point2D.Double b = run.get(i + 1);
                    double r = segmentRadius(segCursor + i, totalSegments, tile) * 1.82;
                    g.setStroke(new BasicStroke((float) r, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(new Line2D.Double(
                            metrics.gridToCenterX(a.x) + 3.0, metrics.gridToCenterY(a.y) + 6.5,
                            metrics.gridToCenterX(b.x) + 3.0, metrics.gridToCenterY(b.y) + 6.5
                    ));
                }
            }
            segCursor += run.size();
        }
        g.setStroke(new BasicStroke(1f));

        // Pass 2: Smooth rounded capsule connectors (drawn tail-to-head so head sits on top)
        int[] runStartIndices = new int[runs.size()];
        int acc = 0;
        for (int rIdx = 0; rIdx < runs.size(); rIdx++) {
            runStartIndices[rIdx] = acc;
            acc += runs.get(rIdx).size();
        }

        for (int rIdx = runs.size() - 1; rIdx >= 0; rIdx--) {
            List<Point2D.Double> run = runs.get(rIdx);
            int baseIdx = runStartIndices[rIdx];

            // Outer shaded outline connectors
            for (int i = run.size() - 2; i >= 0; i--) {
                Point2D.Double a = run.get(i);
                Point2D.Double b = run.get(i + 1);
                double rad = segmentRadius(baseIdx + i, totalSegments, tile);
                double x1 = metrics.gridToCenterX(a.x);
                double y1 = metrics.gridToCenterY(a.y) - 2.0;
                double x2 = metrics.gridToCenterX(b.x);
                double y2 = metrics.gridToCenterY(b.y) - 2.0;

                // Lower darker rim for 3D volume
                g.setColor(TerrainRenderer.darker(theme.snakeBody(), 0.65));
                g.setStroke(new BasicStroke((float) (rad * 2.04), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(x1, y1 + 1.5, x2, y2 + 1.5));

                // Core vibrant body tube
                g.setColor(theme.snakeBody());
                g.setStroke(new BasicStroke((float) (rad * 1.90), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(x1, y1, x2, y2));

                // Top glossy dorsal highlight
                g.setColor(TerrainRenderer.withAlpha(theme.snakeBelly(), 105));
                g.setStroke(new BasicStroke((float) (rad * 0.62), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(x1, y1 - rad * 0.28, x2, y2 - rad * 0.28));
            }
            g.setStroke(new BasicStroke(1f));

            // Pass 3: Overlapping 3D-shaded spherical body joints (tail to neck)
            for (int i = run.size() - 1; i >= 0; i--) {
                int globalIndex = baseIdx + i;
                Point2D.Double p = run.get(i);
                double cx = metrics.gridToCenterX(p.x);
                double cy = metrics.gridToCenterY(p.y) - 2.0;
                double rad = segmentRadius(globalIndex, totalSegments, tile);

                if (globalIndex == 0) {
                    drawHead(g, cx, cy, rad * 1.12, snake.direction(), theme, metrics, nearestFood, animTimeSeconds);
                } else {
                    drawBodyNode(g, cx, cy, rad, theme, globalIndex);
                }
            }
        }
    }

    private void drawBodyNode(Graphics2D g, double cx, double cy, double rad, MapTheme theme, int index) {
        Color main = (index % 2 == 0) ? theme.snakeBody() : TerrainRenderer.brighter(theme.snakeBody(), 1.07);
        RadialGradientPaint spherePaint = new RadialGradientPaint(
                (float) (cx - rad * 0.30), (float) (cy - rad * 0.36), (float) (rad * 1.38),
                new float[]{0.0f, 0.50f, 1.0f},
                new Color[]{theme.snakeBelly(), main, TerrainRenderer.darker(theme.snakeBody(), 0.62)}
        );
        g.setPaint(spherePaint);
        g.fill(new Ellipse2D.Double(cx - rad, cy - rad, rad * 2.0, rad * 2.0));
    }

    private void drawHead(
            Graphics2D g,
            double cx,
            double cy,
            double rad,
            Direction dir,
            MapTheme theme,
            RenderMetrics metrics,
            Food nearestFood,
            double animTimeSeconds
    ) {
        // Subtle animated forked tongue when close to food
        if (nearestFood != null) {
            double fx = metrics.gridToCenterX(nearestFood.position().x());
            double fy = metrics.gridToCenterY(nearestFood.position().y());
            double distCells = Math.hypot(fx - cx, fy - cy) / metrics.tileSize();
            if (distCells < 3.6 && Math.sin(animTimeSeconds * 10.0) > -0.15) {
                double tongueLen = rad * (0.68 + 0.25 * Math.sin(animTimeSeconds * 18.0));
                double tx = cx + dir.dx() * (rad * 0.85 + tongueLen);
                double ty = cy + dir.dy() * (rad * 0.85 + tongueLen);
                double perpX = -dir.dy();
                double perpY = dir.dx();
                Path2D tongue = new Path2D.Double();
                tongue.moveTo(cx + dir.dx() * rad * 0.75, cy + dir.dy() * rad * 0.75);
                tongue.lineTo(tx, ty);
                tongue.moveTo(tx, ty);
                tongue.lineTo(tx + dir.dx() * 4.5 + perpX * 3.5, ty + dir.dy() * 4.5 + perpY * 3.5);
                tongue.moveTo(tx, ty);
                tongue.lineTo(tx + dir.dx() * 4.5 - perpX * 3.5, ty + dir.dy() * 4.5 - perpY * 3.5);
                g.setColor(new Color(244, 63, 94));
                g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(tongue);
                g.setStroke(new BasicStroke(1f));
            }
        }

        // Sculpted 3D glossy head sphere
        RadialGradientPaint headPaint = new RadialGradientPaint(
                (float) (cx - rad * 0.28), (float) (cy - rad * 0.35), (float) (rad * 1.45),
                new float[]{0.0f, 0.45f, 1.0f},
                new Color[]{theme.snakeBelly(), theme.snakeHead(), TerrainRenderer.darker(theme.snakeBody(), 0.58)}
        );
        g.setPaint(headPaint);
        g.fill(new Ellipse2D.Double(cx - rad, cy - rad, rad * 2.0, rad * 2.0));

        // Glossy top sheen on head
        g.setColor(new Color(255, 255, 255, 95));
        g.fill(new Ellipse2D.Double(cx - rad * 0.45, cy - rad * 0.62, rad * 0.65, rad * 0.35));

        // Expressive directional eyes tracking slightly toward food
        double perpX = -dir.dy();
        double perpY = dir.dx();
        double eyeForward = rad * 0.30;
        double eyeSpread = rad * 0.42;
        double eyeR = rad * 0.26;
        double pupilR = eyeR * 0.56;

        double lookX = dir.dx();
        double lookY = dir.dy();
        if (nearestFood != null) {
            double fx = metrics.gridToCenterX(nearestFood.position().x());
            double fy = metrics.gridToCenterY(nearestFood.position().y());
            double d = Math.hypot(fx - cx, fy - cy);
            if (d > 1.0) {
                lookX = 0.55 * dir.dx() + 0.45 * ((fx - cx) / d);
                lookY = 0.55 * dir.dy() + 0.45 * ((fy - cy) / d);
            }
        }

        for (int side : new int[]{-1, 1}) {
            double ex = cx + dir.dx() * eyeForward + perpX * eyeSpread * side;
            double ey = cy + dir.dy() * eyeForward + perpY * eyeSpread * side;
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(ex - eyeR, ey - eyeR, eyeR * 2.0, eyeR * 2.0));

            double px = ex + lookX * eyeR * 0.34;
            double py = ey + lookY * eyeR * 0.34;
            g.setColor(new Color(15, 23, 42));
            g.fill(new Ellipse2D.Double(px - pupilR, py - pupilR, pupilR * 2.0, pupilR * 2.0));

            g.setColor(Color.WHITE);
            double gleamR = pupilR * 0.38;
            g.fill(new Ellipse2D.Double(px - pupilR * 0.4, py - pupilR * 0.4, gleamR * 2, gleamR * 2));
        }
    }

    private static double segmentRadius(int index, int totalSegments, int tile) {
        double maxR = tile * 0.40;
        if (totalSegments <= 1) {
            return maxR;
        }
        double t = (double) index / (totalSegments - 1);
        double taper = 1.0 - 0.34 * Math.pow(t, 1.4);
        return maxR * taper;
    }
}
