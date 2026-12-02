package com.snake25d.render;

import com.snake25d.TestRunner;
import com.snake25d.engine.GameEngine;
import com.snake25d.map.GameMap;
import com.snake25d.map.MapRegistry;
import com.snake25d.model.Direction;
import com.snake25d.model.GridPoint;
import com.snake25d.model.Snake;
import com.snake25d.model.SpeedPreset;
import com.snake25d.storage.HighScoreStore;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

public final class RenderSmokeTest {
    private RenderSmokeTest() {
    }

    public static void runAll() {
        TestRunner.test("testDiscontinuitySplitsInterpolatedRunsAcrossWrapAndPortal", RenderSmokeTest::testDiscontinuitySplitsInterpolatedRunsAcrossWrapAndPortal);
        TestRunner.test("testOffscreenRenderAllStatesAndMapsWithoutException", RenderSmokeTest::testOffscreenRenderAllStatesAndMapsWithoutException);
    }

    private static void testDiscontinuitySplitsInterpolatedRunsAcrossWrapAndPortal() {
        // Wrap-around case: snake wrapped from x=21 to x=0
        Snake wrapSnake = new Snake(
                List.of(new GridPoint(21, 5), new GridPoint(20, 5), new GridPoint(19, 5)),
                Direction.RIGHT
        );
        wrapSnake.advance(new GridPoint(0, 5), false);

        List<List<Point2D.Double>> wrapRuns = SnakeRenderer.computeInterpolatedRuns(wrapSnake, 0.5);
        TestRunner.assertEquals(2, wrapRuns.size(), "wrap-around splits into 2 visual runs");
        for (List<Point2D.Double> run : wrapRuns) {
            for (Point2D.Double pt : run) {
                TestRunner.assertFalse(pt.x > 2.0 && pt.x < 19.0,
                        "no interpolated wrap point may span middle of board: x=" + pt.x);
            }
        }

        // Portal teleport case: snake jumped from (4,4) to (17,11)
        Snake portalSnake = new Snake(
                List.of(new GridPoint(4, 4), new GridPoint(3, 4), new GridPoint(2, 4)),
                Direction.RIGHT
        );
        portalSnake.advance(new GridPoint(17, 11), false);

        List<List<Point2D.Double>> portalRuns = SnakeRenderer.computeInterpolatedRuns(portalSnake, 0.5);
        TestRunner.assertEquals(2, portalRuns.size(), "portal teleport splits into 2 visual runs");
        for (List<Point2D.Double> run : portalRuns) {
            for (Point2D.Double pt : run) {
                TestRunner.assertFalse(pt.x > 6.0 && pt.x < 15.0,
                        "no interpolated portal point may sit mid-board: x=" + pt.x);
            }
        }
    }

    private static void testOffscreenRenderAllStatesAndMapsWithoutException() {
        try {
            Path tempScore = Files.createTempFile("snake25d-render-scores", ".properties");
            HighScoreStore scores = new HighScoreStore(tempScore);
            GameRenderer renderer = new GameRenderer();
            UiLayoutCapture layout = new UiLayoutCapture();
            BufferedImage img = new BufferedImage(RenderMetrics.CANVAS_WIDTH, RenderMetrics.CANVAS_HEIGHT, BufferedImage.TYPE_INT_ARGB);

            // Render MENU
            GameEngine engine = new GameEngine(MapRegistry.defaultMap(), SpeedPreset.STANDARD, new Random(1));
            Graphics2D g = img.createGraphics();
            renderer.renderFrame(g, img.getWidth(), img.getHeight(), engine, scores, false, 0, SpeedPreset.STANDARD, false, 1.25, layout);
            g.dispose();
            TestRunner.assertEquals(5, layout.mapCards().size(), "menu captured 5 map cards");
            TestRunner.assertEquals(3, layout.speedButtons().size(), "menu captured 3 speed buttons");
            TestRunner.assertFalse(layout.playButton().isEmpty(), "menu captured play button");

            // Render PLAYING across all 5 maps
            for (int i = 0; i < MapRegistry.allMaps().size(); i++) {
                GameMap map = MapRegistry.allMaps().get(i);
                engine.startGame(map, SpeedPreset.STANDARD);
                engine.advanceTime(0.05);
                g = img.createGraphics();
                renderer.renderFrame(g, img.getWidth(), img.getHeight(), engine, scores, i % 2 == 0, i, SpeedPreset.STANDARD, false, 2.5 + i, layout);
                g.dispose();
                TestRunner.assertTrue(img.getRGB(RenderMetrics.CANVAS_WIDTH / 2, RenderMetrics.CANVAS_HEIGHT / 2) != 0,
                        "rendered non-empty center pixel for " + map.id());
            }

            // Render PAUSED
            engine.togglePause();
            g = img.createGraphics();
            renderer.renderFrame(g, img.getWidth(), img.getHeight(), engine, scores, false, 0, SpeedPreset.STANDARD, false, 3.0, layout);
            g.dispose();
            TestRunner.assertFalse(layout.overlayPrimaryButton().isEmpty(), "pause overlay primary button");

            // Render GAME_OVER
            GameMap wallMap = GameMap.fromAscii(
                    "wall_hit", "Wall", "Wall", "Wall", false,
                    MapRegistry.byId("ancient_ruins").theme(),
                    List.of(new GridPoint(2, 1), new GridPoint(1, 1), new GridPoint(0, 1)),
                    Direction.RIGHT,
                    new String[]{"....", "...#", "...."}
            );
            engine.startGame(wallMap, SpeedPreset.STANDARD);
            engine.stepTick();
            g = img.createGraphics();
            renderer.renderFrame(g, img.getWidth(), img.getHeight(), engine, scores, false, 1, SpeedPreset.STANDARD, true, 4.0, layout);
            g.dispose();
            TestRunner.assertFalse(layout.overlaySecondaryButton().isEmpty(), "gameover overlay secondary button");

            Files.deleteIfExists(tempScore);
        } catch (Exception e) {
            throw new AssertionError("Offscreen render failed: " + e.getMessage(), e);
        }
    }
}
