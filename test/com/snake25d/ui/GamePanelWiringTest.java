package com.snake25d.ui;

import com.snake25d.TestRunner;
import com.snake25d.audio.SoundEngine;
import com.snake25d.model.Direction;
import com.snake25d.model.GameStatus;
import com.snake25d.model.SpeedPreset;
import com.snake25d.storage.HighScoreStore;

import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.nio.file.Path;

public final class GamePanelWiringTest {
    private GamePanelWiringTest() {
    }

    public static void runAll() {
        TestRunner.test("testKeyboardControlsStartMovePauseRestartMuteAndMenu", GamePanelWiringTest::testKeyboardControlsStartMovePauseRestartMuteAndMenu);
        TestRunner.test("testMapAndSpeedSelectionStartsMatchingMap", GamePanelWiringTest::testMapAndSpeedSelectionStartsMatchingMap);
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
}
