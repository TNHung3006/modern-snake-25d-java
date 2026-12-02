package com.snake25d.ui;

import com.snake25d.TestRunner;
import com.snake25d.audio.SoundEngine;
import com.snake25d.map.GameMap;
import com.snake25d.map.MapRegistry;
import com.snake25d.model.Direction;
import com.snake25d.model.GameStatus;
import com.snake25d.model.GridPoint;
import com.snake25d.model.SpeedPreset;
import com.snake25d.render.RenderMetrics;
import com.snake25d.storage.HighScoreStore;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class GamePanelWiringTest {
    private GamePanelWiringTest() {
    }

    public static void runAll() {
        TestRunner.test("testKeyboardControlsStartMovePauseRestartMuteAndMenu", GamePanelWiringTest::testKeyboardControlsStartMovePauseRestartMuteAndMenu);
        TestRunner.test("testMapAndSpeedSelectionStartsMatchingMap", GamePanelWiringTest::testMapAndSpeedSelectionStartsMatchingMap);
        TestRunner.test("testMousePressedHandlesLeftClickAndIgnoresRightClick", GamePanelWiringTest::testMousePressedHandlesLeftClickAndIgnoresRightClick);
        TestRunner.test("testLiveNewHighScorePersistsOnRestartAndMenuExit", GamePanelWiringTest::testLiveNewHighScorePersistsOnRestartAndMenuExit);
        TestRunner.test("testSpaceDoesNotRestartOnGameOver", GamePanelWiringTest::testSpaceDoesNotRestartOnGameOver);
        TestRunner.test("testShellScriptsQuoteSourcePaths", GamePanelWiringTest::testShellScriptsQuoteSourcePaths);
    }

    private static void testKeyboardControlsStartMovePauseRestartMuteAndMenu() {
        try {
            Path tempScore = Files.createTempFile("snake25d-ui-scores", ".properties");
            SoundEngine sound = new SoundEngine();
            sound.setMuted(true);
            GamePanel panel = new GamePanel(new HighScoreStore(tempScore), sound, false);

            TestRunner.assertEquals(GameStatus.MENU, panel.engine().status(), "starts in MENU");

            panel.handleKeyCode(KeyEvent.VK_ENTER);
            TestRunner.assertEquals(GameStatus.PLAYING, panel.engine().status(), "Enter starts game");

            // Queue WASD UP then tick
            panel.handleKeyCode(KeyEvent.VK_W);
            panel.engine().stepTick();
            TestRunner.assertEquals(Direction.UP, panel.engine().snake().direction(), "W turns UP");

            // Queue Arrow LEFT then tick
            panel.handleKeyCode(KeyEvent.VK_LEFT);
            panel.engine().stepTick();
            TestRunner.assertEquals(Direction.LEFT, panel.engine().snake().direction(), "Arrow LEFT turns LEFT");

            // Pause via Space, resume via P
            panel.handleKeyCode(KeyEvent.VK_SPACE);
            TestRunner.assertEquals(GameStatus.PAUSED, panel.engine().status(), "Space pauses");
            panel.handleKeyCode(KeyEvent.VK_P);
            TestRunner.assertEquals(GameStatus.PLAYING, panel.engine().status(), "P resumes");

            // Mute toggle via M
            boolean beforeMute = sound.isMuted();
            panel.handleKeyCode(KeyEvent.VK_M);
            TestRunner.assertEquals(!beforeMute, sound.isMuted(), "M toggles mute");

            // Restart via R
            panel.handleKeyCode(KeyEvent.VK_R);
            TestRunner.assertEquals(GameStatus.PLAYING, panel.engine().status(), "R restarts to PLAYING");
            TestRunner.assertEquals(0, panel.engine().score(), "R resets score");

            // Return to menu via Escape
            panel.handleKeyCode(KeyEvent.VK_ESCAPE);
            TestRunner.assertEquals(GameStatus.MENU, panel.engine().status(), "Esc returns to MENU");

            panel.stopLoop();
            Files.deleteIfExists(tempScore);
        } catch (Exception e) {
            throw new AssertionError("GamePanel wiring test failed: " + e.getMessage(), e);
        }
    }

    private static void testMapAndSpeedSelectionStartsMatchingMap() {
        try {
            Path tempScore = Files.createTempFile("snake25d-ui-map", ".properties");
            SoundEngine sound = new SoundEngine();
            sound.setMuted(true);
            GamePanel panel = new GamePanel(new HighScoreStore(tempScore), sound, false);

            panel.selectMap(4);
            panel.selectSpeed(SpeedPreset.CHALLENGE);
            panel.startSelectedGame();

            TestRunner.assertEquals(GameStatus.PLAYING, panel.engine().status(), "started selected game");
            TestRunner.assertEquals("portal_temple", panel.engine().map().id(), "selected portal_temple");
            TestRunner.assertEquals(SpeedPreset.CHALLENGE, panel.engine().speedPreset(), "selected CHALLENGE");

            panel.stopLoop();
            Files.deleteIfExists(tempScore);
        } catch (Exception e) {
            throw new AssertionError("Map selection test failed: " + e.getMessage(), e);
        }
    }

    private static void testMousePressedHandlesLeftClickAndIgnoresRightClick() {
        try {
            Path tempScore = Files.createTempFile("snake25d-ui-mouse", ".properties");
            SoundEngine sound = new SoundEngine();
            sound.setMuted(true);
            GamePanel panel = new GamePanel(new HighScoreStore(tempScore), sound, false);
            panel.setSize(RenderMetrics.CANVAS_WIDTH, RenderMetrics.CANVAS_HEIGHT);

            // Render once so menu layout hitboxes are populated
            BufferedImage img = new BufferedImage(RenderMetrics.CANVAS_WIDTH, RenderMetrics.CANVAS_HEIGHT, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            panel.paint(g);
            g.dispose();

            // Center of Play button (x=520, y=647)
            int playX = RenderMetrics.CANVAS_WIDTH / 2;
            int playY = 647;

            // Right mouse press should NOT start the game
            MouseEvent rightPress = new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                    MouseEvent.BUTTON3_DOWN_MASK, playX, playY, 1, false, MouseEvent.BUTTON3);
            for (MouseListener ml : panel.getMouseListeners()) {
                ml.mousePressed(rightPress);
            }
            TestRunner.assertEquals(GameStatus.MENU, panel.engine().status(), "right press must not start game");

            // Left mouse press alone (without mouseClicked) MUST start the game
            MouseEvent leftPress = new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                    MouseEvent.BUTTON1_DOWN_MASK, playX, playY, 1, false, MouseEvent.BUTTON1);
            for (MouseListener ml : panel.getMouseListeners()) {
                ml.mousePressed(leftPress);
            }
            TestRunner.assertEquals(GameStatus.PLAYING, panel.engine().status(), "left mousePressed starts game even if cursor moves before release");

            panel.stopLoop();
            Files.deleteIfExists(tempScore);
        } catch (Exception e) {
            throw new AssertionError("Mouse press test failed: " + e.getMessage(), e);
        }
    }

    private static void testLiveNewHighScorePersistsOnRestartAndMenuExit() {
        try {
            Path tempScore = Files.createTempFile("snake25d-ui-live-score", ".properties");
            HighScoreStore store = new HighScoreStore(tempScore);
            SoundEngine sound = new SoundEngine();
            sound.setMuted(true);
            GamePanel panel = new GamePanel(store, sound, false);

            // Start tiny 1-row map where snake immediately eats food on tick 1
            GameMap map = GameMap.fromAscii(
                    "live_score_map", "Live", "Live", "Live", true,
                    MapRegistry.defaultMap().theme(),
                    List.of(new GridPoint(2, 0), new GridPoint(1, 0), new GridPoint(0, 0)),
                    Direction.RIGHT,
                    new String[]{"....."}
            );
            panel.engine().startGame(map, SpeedPreset.STANDARD);
            // Drive ticks until snake eats at least 1 food (on a 5-cell wrap row, within 2 ticks)
            for (int i = 0; i < 4 && panel.engine().score() == 0; i++) {
                panel.engine().stepTick();
            }
            TestRunner.assertTrue(panel.engine().score() > 0, "scored at least once before restart");
            int earned = panel.engine().score();

            // Press Esc to exit to menu BEFORE dying -> live record must be persisted!
            panel.handleKeyCode(KeyEvent.VK_ESCAPE);
            TestRunner.assertEquals(earned, store.getBestScore("live_score_map"), "Esc persists live score before returning to menu");

            panel.stopLoop();
            Files.deleteIfExists(tempScore);
        } catch (Exception e) {
            throw new AssertionError("Live score persistence test failed: " + e.getMessage(), e);
        }
    }

    private static void testSpaceDoesNotRestartOnGameOver() {
        try {
            Path tempScore = Files.createTempFile("snake25d-ui-space", ".properties");
            SoundEngine sound = new SoundEngine();
            sound.setMuted(true);
            GamePanel panel = new GamePanel(new HighScoreStore(tempScore), sound, false);

            GameMap wallMap = GameMap.fromAscii(
                    "wall_space", "Wall", "Wall", "Wall", false,
                    MapRegistry.byId("ancient_ruins").theme(),
                    List.of(new GridPoint(2, 1), new GridPoint(1, 1), new GridPoint(0, 1)),
                    Direction.RIGHT,
                    new String[]{"....", "...#", "...."}
            );
            panel.engine().startGame(wallMap, SpeedPreset.STANDARD);
            panel.engine().stepTick();
            TestRunner.assertEquals(GameStatus.GAME_OVER, panel.engine().status(), "in GAME_OVER");

            panel.handleKeyCode(KeyEvent.VK_SPACE);
            TestRunner.assertEquals(GameStatus.GAME_OVER, panel.engine().status(), "Space must NOT skip GAME_OVER screen");

            panel.handleKeyCode(KeyEvent.VK_ENTER);
            TestRunner.assertEquals(GameStatus.PLAYING, panel.engine().status(), "Enter restarts from GAME_OVER");

            panel.stopLoop();
            Files.deleteIfExists(tempScore);
        } catch (Exception e) {
            throw new AssertionError("Space game over test failed: " + e.getMessage(), e);
        }
    }

    private static void testShellScriptsQuoteSourcePaths() {
        try {
            String runSh = Files.readString(Path.of("scripts", "run.sh"), StandardCharsets.UTF_8);
            String testSh = Files.readString(Path.of("scripts", "test.sh"), StandardCharsets.UTF_8);
            TestRunner.assertTrue(runSh.contains("cd \"$ROOT_DIR\"") || runSh.contains("sed "),
                    "run.sh must handle spaces in repo path");
            TestRunner.assertTrue(testSh.contains("cd \"$ROOT_DIR\"") || testSh.contains("sed "),
                    "test.sh must handle spaces in repo path");
        } catch (Exception e) {
            throw new AssertionError("Shell script check failed: " + e.getMessage(), e);
        }
    }
}
