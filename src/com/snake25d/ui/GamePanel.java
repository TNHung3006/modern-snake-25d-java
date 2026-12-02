package com.snake25d.ui;

import com.snake25d.audio.SoundEffect;
import com.snake25d.audio.SoundEngine;
import com.snake25d.engine.GameEngine;
import com.snake25d.engine.GameEvent;
import com.snake25d.map.GameMap;
import com.snake25d.map.MapRegistry;
import com.snake25d.model.Direction;
import com.snake25d.model.GameStatus;
import com.snake25d.model.SpeedPreset;
import com.snake25d.render.GameRenderer;
import com.snake25d.render.RenderMetrics;
import com.snake25d.render.UiLayoutCapture;
import com.snake25d.storage.HighScoreStore;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Objects;

public final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int TARGET_FRAME_MS = 16;

    private final transient HighScoreStore scoreStore;
    private final transient SoundEngine soundEngine;
    private final transient GameRenderer renderer = new GameRenderer();
    private final transient UiLayoutCapture layoutCapture = new UiLayoutCapture();
    private final transient GameEngine engine;
    private final Timer loopTimer;

    private int selectedMapIndex = 0;
    private SpeedPreset selectedSpeed = SpeedPreset.STANDARD;
    private boolean isNewRecord = false;
    private double animTimeSeconds = 0.0;
    private long lastNanoTime = System.nanoTime();

    public GamePanel(HighScoreStore scoreStore, SoundEngine soundEngine) {
        this(scoreStore, soundEngine, true);
    }

    public GamePanel(HighScoreStore scoreStore, SoundEngine soundEngine, boolean startLoop) {
        this.scoreStore = Objects.requireNonNull(scoreStore, "scoreStore");
        this.soundEngine = Objects.requireNonNull(soundEngine, "soundEngine");
        this.engine = new GameEngine(MapRegistry.defaultMap(), selectedSpeed);

        setPreferredSize(new Dimension(RenderMetrics.CANVAS_WIDTH, RenderMetrics.CANVAS_HEIGHT));
        setFocusable(true);
        setDoubleBuffered(true);

        installKeyBindings();
        installMouseListeners();

        this.loopTimer = new Timer(TARGET_FRAME_MS, e -> onFrameTick());
        this.loopTimer.setCoalesce(true);
        if (startLoop) {
            startLoop();
        }
    }

    public void startLoop() {
        lastNanoTime = System.nanoTime();
        if (!loopTimer.isRunning()) {
            loopTimer.start();
        }
    }

    public void stopLoop() {
        persistCurrentScore();
        if (loopTimer.isRunning()) {
            loopTimer.stop();
        }
    }

    public GameEngine engine() {
        return engine;
    }

    public void selectMap(int index) {
        int count = MapRegistry.allMaps().size();
        if (index >= 0 && index < count) {
            selectedMapIndex = index;
        }
    }

    public void selectSpeed(SpeedPreset preset) {
        if (preset != null) {
            selectedSpeed = preset;
        }
    }

    public void startSelectedGame() {
        GameMap chosen = MapRegistry.allMaps().get(selectedMapIndex);
        isNewRecord = false;
        engine.startGame(chosen, selectedSpeed);
        soundEngine.play(SoundEffect.UI_CLICK);
        repaint();
    }

    public void handleKeyCode(int keyCode) {
        if (keyCode == KeyEvent.VK_M) {
            soundEngine.toggleMute();
            repaint();
            return;
        }

        GameStatus status = engine.status();
        if (status == GameStatus.MENU) {
            handleMenuKey(keyCode);
            return;
        }

        if (keyCode == KeyEvent.VK_ESCAPE) {
            persistCurrentScore();
            engine.returnToMenu();
            soundEngine.play(SoundEffect.UI_CLICK);
            repaint();
            return;
        }

        if (status == GameStatus.PLAYING) {
            switch (keyCode) {
                case KeyEvent.VK_W, KeyEvent.VK_UP -> engine.queueDirection(Direction.UP);
                case KeyEvent.VK_S, KeyEvent.VK_DOWN -> engine.queueDirection(Direction.DOWN);
                case KeyEvent.VK_A, KeyEvent.VK_LEFT -> engine.queueDirection(Direction.LEFT);
                case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> engine.queueDirection(Direction.RIGHT);
                case KeyEvent.VK_SPACE, KeyEvent.VK_P -> {
                    engine.togglePause();
                    soundEngine.play(SoundEffect.UI_CLICK);
                }
                case KeyEvent.VK_R -> restartCurrentGame();
                default -> {
                    // Ignore unbound keys
                }
            }
        } else if (status == GameStatus.PAUSED) {
            switch (keyCode) {
                case KeyEvent.VK_SPACE, KeyEvent.VK_P, KeyEvent.VK_ENTER -> {
                    engine.togglePause();
                    soundEngine.play(SoundEffect.UI_CLICK);
                }
                case KeyEvent.VK_R -> restartCurrentGame();
                default -> {
                    // Ignore unbound keys
                }
            }
        } else if (status == GameStatus.GAME_OVER || status == GameStatus.VICTORY) {
            if (keyCode == KeyEvent.VK_R || keyCode == KeyEvent.VK_ENTER) {
                restartCurrentGame();
            }
        }
        repaint();
    }

    private void handleMenuKey(int keyCode) {
        int mapCount = MapRegistry.allMaps().size();
        switch (keyCode) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> {
                selectedMapIndex = Math.floorMod(selectedMapIndex - 1, mapCount);
                soundEngine.play(SoundEffect.UI_CLICK);
            }
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> {
                selectedMapIndex = Math.floorMod(selectedMapIndex + 1, mapCount);
                soundEngine.play(SoundEffect.UI_CLICK);
            }
            case KeyEvent.VK_UP, KeyEvent.VK_W -> {
                if (selectedMapIndex >= 3) {
                    selectedMapIndex -= 3;
                    soundEngine.play(SoundEffect.UI_CLICK);
                }
            }
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> {
                if (selectedMapIndex < 3) {
                    selectedMapIndex = Math.min(mapCount - 1, selectedMapIndex + 3);
                    soundEngine.play(SoundEffect.UI_CLICK);
                }
            }
            case KeyEvent.VK_1 -> {
                selectedSpeed = SpeedPreset.RELAXED;
                soundEngine.play(SoundEffect.UI_CLICK);
            }
            case KeyEvent.VK_2 -> {
                selectedSpeed = SpeedPreset.STANDARD;
                soundEngine.play(SoundEffect.UI_CLICK);
            }
            case KeyEvent.VK_3 -> {
                selectedSpeed = SpeedPreset.CHALLENGE;
                soundEngine.play(SoundEffect.UI_CLICK);
            }
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> startSelectedGame();
            default -> {
                // Ignore unbound keys
            }
        }
        repaint();
    }

    private void restartCurrentGame() {
        persistCurrentScore();
        isNewRecord = false;
        engine.restart();
        soundEngine.play(SoundEffect.UI_CLICK);
        repaint();
    }

    private void persistCurrentScore() {
        if (engine.score() > 0 && scoreStore.recordScore(engine.map().id(), engine.score())) {
            isNewRecord = true;
        }
    }

    private void onFrameTick() {
        long now = System.nanoTime();
        double dt = (now - lastNanoTime) / 1_000_000_000.0;
        lastNanoTime = now;
        if (dt < 0.0) {
            dt = 0.0;
        }
        animTimeSeconds += Math.min(dt, 0.10);

        List<GameEvent> events = engine.advanceTime(dt);
        handleEngineEvents(events);
        repaint();
    }

    private void handleEngineEvents(List<GameEvent> events) {
        for (GameEvent event : events) {
            switch (event) {
                case FOOD_EATEN -> {
                    persistCurrentScore();
                    soundEngine.play(SoundEffect.EAT_REGULAR);
                }
                case BONUS_EATEN -> {
                    persistCurrentScore();
                    soundEngine.play(SoundEffect.EAT_BONUS);
                }
                case PORTAL_USED -> soundEngine.play(SoundEffect.PORTAL);
                case GAME_OVER -> {
                    persistCurrentScore();
                    soundEngine.play(SoundEffect.GAME_OVER);
                }
                case VICTORY -> {
                    persistCurrentScore();
                    soundEngine.play(SoundEffect.VICTORY);
                }
                case ICE_BOOST -> {
                    // Visual frosty particle trail handles feedback without audio spam
                }
            }
        }
    }

    private void installKeyBindings() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        int[] keys = {
                KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D,
                KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT,
                KeyEvent.VK_SPACE, KeyEvent.VK_P, KeyEvent.VK_R,
                KeyEvent.VK_ENTER, KeyEvent.VK_ESCAPE, KeyEvent.VK_M,
                KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3
        };
        for (int keyCode : keys) {
            String actionId = "key_" + keyCode;
            im.put(KeyStroke.getKeyStroke(keyCode, 0), actionId);
            am.put(actionId, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleKeyCode(keyCode);
                }
            });
        }
    }

    private void installMouseListeners() {
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                Point pt = UiLayoutCapture.toLogicalPoint(e.getPoint(), getWidth(), getHeight());
                handleLogicalClick(pt, e.getClickCount());
                requestFocusInWindow();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                Point pt = UiLayoutCapture.toLogicalPoint(e.getPoint(), getWidth(), getHeight());
                setCursor(isOverClickable(pt) ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        };
        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
    }

    private void handleLogicalClick(Point pt, int clickCount) {
        GameStatus status = engine.status();
        if (status == GameStatus.MENU) {
            List<Rectangle> cards = layoutCapture.mapCards();
            for (int i = 0; i < cards.size(); i++) {
                if (cards.get(i).contains(pt)) {
                    selectMap(i);
                    if (clickCount >= 2) {
                        startSelectedGame();
                    } else {
                        soundEngine.play(SoundEffect.UI_CLICK);
                        repaint();
                    }
                    return;
                }
            }
            List<Rectangle> speeds = layoutCapture.speedButtons();
            SpeedPreset[] presets = SpeedPreset.values();
            for (int i = 0; i < Math.min(speeds.size(), presets.length); i++) {
                if (speeds.get(i).contains(pt)) {
                    selectSpeed(presets[i]);
                    soundEngine.play(SoundEffect.UI_CLICK);
                    repaint();
                    return;
                }
            }
            if (layoutCapture.playButton().contains(pt)) {
                startSelectedGame();
            }
            return;
        }

        if (layoutCapture.muteButton().contains(pt)) {
            soundEngine.toggleMute();
            repaint();
            return;
        }
        if (layoutCapture.pauseButton().contains(pt) && (status == GameStatus.PLAYING || status == GameStatus.PAUSED)) {
            engine.togglePause();
            soundEngine.play(SoundEffect.UI_CLICK);
            repaint();
            return;
        }
        if (status == GameStatus.PAUSED || status == GameStatus.GAME_OVER || status == GameStatus.VICTORY) {
            if (layoutCapture.overlayPrimaryButton().contains(pt)) {
                if (status == GameStatus.PAUSED) {
                    engine.togglePause();
                    soundEngine.play(SoundEffect.UI_CLICK);
                    repaint();
                } else {
                    restartCurrentGame();
                }
            } else if (layoutCapture.overlaySecondaryButton().contains(pt)) {
                persistCurrentScore();
                engine.returnToMenu();
                soundEngine.play(SoundEffect.UI_CLICK);
                repaint();
            }
        }
    }

    private boolean isOverClickable(Point pt) {
        if (engine.status() == GameStatus.MENU) {
            for (Rectangle r : layoutCapture.mapCards()) {
                if (r.contains(pt)) {
                    return true;
                }
            }
            for (Rectangle r : layoutCapture.speedButtons()) {
                if (r.contains(pt)) {
                    return true;
                }
            }
            return layoutCapture.playButton().contains(pt);
        }
        if (layoutCapture.muteButton().contains(pt) || layoutCapture.pauseButton().contains(pt)) {
            return true;
        }
        return layoutCapture.overlayPrimaryButton().contains(pt)
                || layoutCapture.overlaySecondaryButton().contains(pt);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            renderer.renderFrame(
                    g2, getWidth(), getHeight(),
                    engine, scoreStore, soundEngine.isMuted(),
                    selectedMapIndex, selectedSpeed, isNewRecord,
                    animTimeSeconds, layoutCapture
            );
        } finally {
            g2.dispose();
        }
    }
}
