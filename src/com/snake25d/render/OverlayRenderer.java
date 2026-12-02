package com.snake25d.render;

import com.snake25d.engine.GameEngine;
import com.snake25d.map.GameMap;
import com.snake25d.model.GameStatus;
import com.snake25d.model.SpeedPreset;
import com.snake25d.model.TileType;
import com.snake25d.storage.HighScoreStore;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public final class OverlayRenderer {
    private static final String FONT_FAMILY = "SansSerif";
    private final TerrainRenderer terrainRenderer;

    public OverlayRenderer(TerrainRenderer terrainRenderer) {
        this.terrainRenderer = terrainRenderer;
    }

    public void renderHud(
            Graphics2D g,
            RenderMetrics metrics,
            GameEngine engine,
            int bestScore,
            boolean muted,
            Rectangle muteBtnOut,
            Rectangle pauseBtnOut
    ) {
        int w = RenderMetrics.CANVAS_WIDTH;
        int h = RenderMetrics.HUD_HEIGHT;

        // Translucent frosted top bar
        g.setColor(new Color(11, 18, 30, 220));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(255, 255, 255, 26));
        g.drawLine(0, h - 1, w, h - 1);

        // Left: Map title & mechanic pill
        GameMap map = engine.map();
        g.setColor(Color.WHITE);
        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        g.drawString(map.name(), 24, 28);

        g.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        g.setColor(map.theme().accent());
        g.drawString(map.mechanicLabel() + "  •  " + engine.speedPreset().displayName(), 24, 48);

        // Center: Score & Best Score pills
        int liveBest = Math.max(bestScore, engine.score());
        drawMetricPill(g, 370, 12, 130, 40, "ĐIỂM", String.valueOf(engine.score()), new Color(56, 189, 248));
        drawMetricPill(g, 514, 12, 136, 40, "KỶ LỤC", String.valueOf(liveBest), new Color(250, 204, 21));

        // Active terrain status pill (Ice / Sand / Portal hint)
        TileType active = engine.activeTerrainTile();
        if (active == TileType.ICE) {
            drawStatusBadge(g, 666, 17, 134, 30, "⚡ Băng +45%", new Color(56, 189, 248));
        } else if (active == TileType.SAND) {
            drawStatusBadge(g, 666, 17, 134, 30, "⏳ Cát -35%", new Color(251, 146, 60));
        }

        // Right: Mute & Pause buttons
        muteBtnOut.setBounds(w - 210, 14, 90, 36);
        pauseBtnOut.setBounds(w - 110, 14, 90, 36);
        drawPillButton(g, muteBtnOut, muted ? "Tắt loa" : "Âm thanh", muted ? new Color(100, 116, 139) : new Color(30, 64, 175), false);
        drawPillButton(g, pauseBtnOut, engine.status() == GameStatus.PAUSED ? "Tiếp tục" : "Tạm dừng", new Color(51, 65, 85), false);
    }

    public void renderMenu(
            Graphics2D g,
            RenderMetrics metrics,
            List<GameMap> maps,
            int selectedMapIndex,
            SpeedPreset selectedSpeed,
            HighScoreStore scores,
            List<Rectangle> mapCardBoundsOut,
            List<Rectangle> speedBtnBoundsOut,
            Rectangle playBtnOut
    ) {
        int w = RenderMetrics.CANVAS_WIDTH;
        int h = RenderMetrics.CANVAS_HEIGHT;

        // Deep modern gradient backdrop
        g.setPaint(new GradientPaint(0, 0, new Color(10, 16, 30), w, h, new Color(22, 30, 52)));
        g.fillRect(0, 0, w, h);

        // Header title
        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 34));
        g.setColor(Color.WHITE);
        drawCenteredString(g, "RẮN SĂN MỒI 2.5D", w / 2, 54);

        g.setFont(new Font(FONT_FAMILY, Font.PLAIN, 15));
        g.setColor(new Color(148, 163, 184));
        drawCenteredString(g, "Chọn bản đồ địa hình & tốc độ — Điều khiển bằng WASD hoặc phím mũi tên", w / 2, 82);

        // 5 Map Cards: top row 3 cards, bottom row 2 cards centered
        mapCardBoundsOut.clear();
        int cardW = 296;
        int cardH = 198;
        int gapX = 24;
        int gapY = 20;
        int topStartX = (w - (cardW * 3 + gapX * 2)) / 2;
        int bottomStartX = (w - (cardW * 2 + gapX)) / 2;
        int row1Y = 108;
        int row2Y = row1Y + cardH + gapY;

        for (int i = 0; i < maps.size(); i++) {
            int cx = (i < 3) ? topStartX + i * (cardW + gapX) : bottomStartX + (i - 3) * (cardW + gapX);
            int cy = (i < 3) ? row1Y : row2Y;
            Rectangle cardRect = new Rectangle(cx, cy, cardW, cardH);
            mapCardBoundsOut.add(cardRect);

            GameMap map = maps.get(i);
            boolean selected = (i == selectedMapIndex);
            drawMapCard(g, cardRect, map, scores.getBestScore(map.id()), selected);
        }

        // Speed selector bar
        int speedY = 556;
        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        g.setColor(new Color(203, 213, 225));
        drawCenteredString(g, "Tốc độ chơi:", w / 2, speedY - 10);

        speedBtnBoundsOut.clear();
        SpeedPreset[] presets = SpeedPreset.values();
        int btnW = 148;
        int btnH = 38;
        int btnGap = 16;
        int speedStartX = (w - (presets.length * btnW + (presets.length - 1) * btnGap)) / 2;
        for (int i = 0; i < presets.length; i++) {
            Rectangle r = new Rectangle(speedStartX + i * (btnW + btnGap), speedY + 4, btnW, btnH);
            speedBtnBoundsOut.add(r);
            boolean active = presets[i] == selectedSpeed;
            drawPillButton(g, r, presets[i].displayName(),
                    active ? new Color(16, 185, 129) : new Color(30, 41, 59), active);
        }

        // Primary "Chơi ngay" button
        int playW = 240;
        int playH = 50;
        playBtnOut.setBounds((w - playW) / 2, 622, playW, playH);
        g.setPaint(new GradientPaint(playBtnOut.x, playBtnOut.y, new Color(34, 197, 94),
                playBtnOut.x, playBtnOut.y + playBtnOut.height, new Color(16, 163, 74)));
        g.fill(new RoundRectangle2D.Double(playBtnOut.x, playBtnOut.y, playBtnOut.width, playBtnOut.height, 14, 14));
        g.setColor(new Color(255, 255, 255, 110));
        g.draw(new RoundRectangle2D.Double(playBtnOut.x + 1, playBtnOut.y + 1, playBtnOut.width - 2, playBtnOut.height - 2, 13, 13));
        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        g.setColor(Color.WHITE);
        drawCenteredString(g, "CHƠI NGAY (Enter)", playBtnOut.x + playBtnOut.width / 2, playBtnOut.y + 32);

        // Footer quick controls hint
        g.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        g.setColor(new Color(148, 163, 184));
        drawCenteredString(g, "WASD / Mũi tên: Di chuyển  •  Space / P: Tạm dừng  •  R: Chơi lại  •  M: Loa  •  Esc: Menu", w / 2, 718);
    }

    public void renderEndOrPauseOverlay(
            Graphics2D g,
            RenderMetrics metrics,
            GameStatus status,
            int score,
            int bestScore,
            boolean isNewRecord,
            Rectangle primaryBtnOut,
            Rectangle secondaryBtnOut
    ) {
        int w = RenderMetrics.CANVAS_WIDTH;
        int h = RenderMetrics.CANVAS_HEIGHT;

        // Frosted dark veil over the board
        g.setColor(new Color(7, 11, 22, 178));
        g.fillRect(0, RenderMetrics.HUD_HEIGHT, w, h - RenderMetrics.HUD_HEIGHT);

        int panelW = 420;
        int panelH = 278;
        int px = (w - panelW) / 2;
        int py = (h - panelH) / 2 + 16;

        // Modal shadow & card
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(px + 6, py + 10, panelW, panelH, 22, 22);
        g.setPaint(new GradientPaint(px, py, new Color(24, 34, 54, 246), px, py + panelH, new Color(15, 23, 42, 246)));
        g.fillRoundRect(px, py, panelW, panelH, 22, 22);
        g.setColor(new Color(255, 255, 255, 50));
        g.drawRoundRect(px, py, panelW, panelH, 22, 22);

        String title;
        Color titleColor;
        String primaryLabel;
        if (status == GameStatus.PAUSED) {
            title = "TẠM DỪNG";
            titleColor = new Color(56, 189, 248);
            primaryLabel = "Tiếp tục (Space)";
        } else if (status == GameStatus.VICTORY) {
            title = "CHIẾN THẮNG!";
            titleColor = new Color(74, 222, 128);
            primaryLabel = "Chơi lại (Enter)";
        } else {
            title = "KẾT THÚC";
            titleColor = new Color(248, 113, 113);
            primaryLabel = "Chơi lại (Enter)";
        }

        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 30));
        g.setColor(titleColor);
        drawCenteredString(g, title, px + panelW / 2, py + 58);

        if (isNewRecord && status != GameStatus.PAUSED) {
            drawStatusBadge(g, px + panelW / 2 - 74, py + 72, 148, 26, "★ KỶ LỤC MỚI!", new Color(250, 204, 21));
        }

        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 20));
        g.setColor(Color.WHITE);
        drawCenteredString(g, "Điểm của bạn: " + score, px + panelW / 2, py + 132);

        g.setFont(new Font(FONT_FAMILY, Font.PLAIN, 15));
        g.setColor(new Color(148, 163, 184));
        drawCenteredString(g, "Kỷ lục bản đồ này: " + Math.max(score, bestScore), px + panelW / 2, py + 160);

        int btnW = 176;
        int btnH = 44;
        int btnY = py + 198;
        primaryBtnOut.setBounds(px + 28, btnY, btnW, btnH);
        secondaryBtnOut.setBounds(px + panelW - 28 - btnW, btnY, btnW, btnH);

        drawPillButton(g, primaryBtnOut, primaryLabel, new Color(16, 185, 129), true);
        drawPillButton(g, secondaryBtnOut, "Chọn Map (Esc)", new Color(51, 65, 85), false);
    }

    private void drawMapCard(Graphics2D g, Rectangle rect, GameMap map, int bestScore, boolean selected) {
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRoundRect(rect.x + 3, rect.y + 5, rect.width, rect.height, 16, 16);

        g.setColor(selected ? new Color(28, 42, 68) : new Color(19, 28, 46));
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 16, 16);

        g.setStroke(new BasicStroke(selected ? 2.6f : 1.2f));
        g.setColor(selected ? map.theme().accent() : new Color(255, 255, 255, 32));
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 16, 16);
        g.setStroke(new BasicStroke(1f));

        // Live 2.5D mini map preview
        Rectangle previewRect = new Rectangle(rect.x + 14, rect.y + 12, rect.width - 28, 102);
        terrainRenderer.renderMiniPreview(g, map, previewRect);

        // Map name & high score
        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        g.setColor(Color.WHITE);
        g.drawString(map.name(), rect.x + 14, rect.y + 138);

        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        g.setColor(new Color(250, 204, 21));
        String bestText = "Kỷ lục: " + bestScore;
        FontMetrics fm = g.getFontMetrics();
        g.drawString(bestText, rect.x + rect.width - 14 - fm.stringWidth(bestText), rect.y + 138);

        // Mechanic pill
        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        g.setColor(map.theme().accent());
        g.drawString("• " + map.mechanicLabel(), rect.x + 14, rect.y + 160);

        g.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        g.setColor(new Color(148, 163, 184));
        g.drawString(trimToWidth(g, map.description(), rect.width - 28), rect.x + 14, rect.y + 181);
    }

    private void drawMetricPill(Graphics2D g, int x, int y, int w, int h, String label, String value, Color accent) {
        g.setColor(new Color(30, 41, 59, 210));
        g.fillRoundRect(x, y, w, h, 10, 10);
        g.setColor(TerrainRenderer.withAlpha(accent, 90));
        g.drawRoundRect(x, y, w, h, 10, 10);

        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        g.setColor(new Color(148, 163, 184));
        g.drawString(label, x + 12, y + 15);

        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        g.setColor(accent);
        g.drawString(value, x + 12, y + 34);
    }

    private void drawStatusBadge(Graphics2D g, int x, int y, int w, int h, String text, Color accent) {
        g.setColor(TerrainRenderer.withAlpha(accent, 42));
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setColor(accent);
        g.drawRoundRect(x, y, w, h, 14, 14);
        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        drawCenteredString(g, text, x + w / 2, y + h / 2 + 4);
    }

    private void drawPillButton(Graphics2D g, Rectangle rect, String text, Color bg, boolean highlightBorder) {
        g.setColor(bg);
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);
        g.setColor(highlightBorder ? new Color(255, 255, 255, 160) : new Color(255, 255, 255, 45));
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);

        g.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        g.setColor(Color.WHITE);
        drawCenteredString(g, text, rect.x + rect.width / 2, rect.y + rect.height / 2 + 5);
    }

    private void drawCenteredString(Graphics2D g, String text, int centerX, int baselineY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
    }

    private String trimToWidth(Graphics2D g, String text, int maxWidth) {
        FontMetrics fm = g.getFontMetrics();
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String suffix = "...";
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end) + suffix) > maxWidth) {
            end--;
        }
        return text.substring(0, end) + suffix;
    }
}
