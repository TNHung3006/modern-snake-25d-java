package com.snake25d.render;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class UiLayoutCapture {
    private final List<Rectangle> mapCards = new ArrayList<>();
    private final List<Rectangle> speedButtons = new ArrayList<>();
    private final Rectangle playButton = new Rectangle();
    private final Rectangle muteButton = new Rectangle();
    private final Rectangle pauseButton = new Rectangle();
    private final Rectangle overlayPrimaryButton = new Rectangle();
    private final Rectangle overlaySecondaryButton = new Rectangle();

    public void reset() {
        mapCards.clear();
        speedButtons.clear();
        playButton.setBounds(0, 0, 0, 0);
        muteButton.setBounds(0, 0, 0, 0);
        pauseButton.setBounds(0, 0, 0, 0);
        overlayPrimaryButton.setBounds(0, 0, 0, 0);
        overlaySecondaryButton.setBounds(0, 0, 0, 0);
    }

    public List<Rectangle> mapCards() {
        return Collections.unmodifiableList(mapCards);
    }

    public List<Rectangle> mutableMapCards() {
        return mapCards;
    }

    public List<Rectangle> speedButtons() {
        return Collections.unmodifiableList(speedButtons);
    }

    public List<Rectangle> mutableSpeedButtons() {
        return speedButtons;
    }

    public Rectangle playButton() {
        return playButton;
    }

    public Rectangle muteButton() {
        return muteButton;
    }

    public Rectangle pauseButton() {
        return pauseButton;
    }

    public Rectangle overlayPrimaryButton() {
        return overlayPrimaryButton;
    }

    public Rectangle overlaySecondaryButton() {
        return overlaySecondaryButton;
    }

    public static Point toLogicalPoint(Point panelPoint, int panelWidth, int panelHeight) {
        if (panelPoint == null || panelWidth <= 0 || panelHeight <= 0) {
            return new Point(-1, -1);
        }
        double scale = Math.min(
                (double) panelWidth / RenderMetrics.CANVAS_WIDTH,
                (double) panelHeight / RenderMetrics.CANVAS_HEIGHT
        );
        double offsetX = (panelWidth - RenderMetrics.CANVAS_WIDTH * scale) / 2.0;
        double offsetY = (panelHeight - RenderMetrics.CANVAS_HEIGHT * scale) / 2.0;
        int lx = (int) Math.round((panelPoint.x - offsetX) / scale);
        int ly = (int) Math.round((panelPoint.y - offsetY) / scale);
        return new Point(lx, ly);
    }
}
