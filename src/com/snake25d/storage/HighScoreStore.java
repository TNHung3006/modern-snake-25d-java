package com.snake25d.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class HighScoreStore {
    private final Path filePath;
    private final Map<String, Integer> scores = new LinkedHashMap<>();

    public HighScoreStore() {
        this(Path.of(System.getProperty("user.home"), ".modern-snake-25d", "highscores.properties"));
    }

    public HighScoreStore(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "filePath");
        load();
    }

    public synchronized int getBestScore(String mapId) {
        if (mapId == null) {
            return 0;
        }
        return scores.getOrDefault(mapId, 0);
    }

    public synchronized boolean recordScore(String mapId, int score) {
        if (mapId == null || mapId.isBlank() || score <= 0) {
            return false;
        }
        int current = scores.getOrDefault(mapId, 0);
        if (score > current) {
            scores.put(mapId, score);
            save();
            return true;
        }
        return false;
    }

    public synchronized Map<String, Integer> allScores() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(scores));
    }

    private void load() {
        if (!Files.exists(filePath)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eq = line.indexOf('=');
                if (eq <= 0 || eq == line.length() - 1) {
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String valueStr = line.substring(eq + 1).trim();
                if (key.isEmpty()) {
                    continue;
                }
                try {
                    int value = Integer.parseInt(valueStr);
                    if (value >= 0) {
                        scores.put(key, Math.max(scores.getOrDefault(key, 0), value));
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore malformed score values gracefully
                }
            }
        } catch (IOException ignored) {
            // Degrade cleanly if storage file cannot be read
        }
    }

    private void save() {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            StringBuilder sb = new StringBuilder();
            sb.append("# Modern 2.5D Snake High Scores\n");
            for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                sb.append(entry.getKey()).append('=').append(entry.getValue()).append('\n');
            }
            Files.writeString(filePath, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // Degrade cleanly if disk is read-only or unavailable
        }
    }
}
