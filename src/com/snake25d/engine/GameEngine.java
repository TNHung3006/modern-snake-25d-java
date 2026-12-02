package com.snake25d.engine;

import com.snake25d.map.GameMap;
import com.snake25d.model.Direction;
import com.snake25d.model.Food;
import com.snake25d.model.GameStatus;
import com.snake25d.model.GridPoint;
import com.snake25d.model.Snake;
import com.snake25d.model.SpeedPreset;
import com.snake25d.model.TileType;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

public final class GameEngine {
    public static final int REGULAR_FOOD_POINTS = 10;
    public static final int BONUS_FOOD_POINTS = 30;
    public static final int BONUS_SPAWN_INTERVAL = 5;
    public static final double BONUS_DURATION_SECONDS = 7.0;
    public static final double MAX_FRAME_DELTA_SECONDS = 0.10;

    private final Random random;
    private final InputBuffer inputBuffer = new InputBuffer();
    private final ParticleSystem particles;

    private GameMap map;
    private SpeedPreset speedPreset;
    private GameStatus status;
    private Snake snake;
    private Food regularFood;
    private Food bonusFood;
    private int score;
    private int regularFoodsEaten;
    private double accumulatorSeconds;
    private boolean justTeleported;

    public GameEngine(GameMap map, SpeedPreset speedPreset) {
        this(map, speedPreset, new Random());
    }

    public GameEngine(GameMap map, SpeedPreset speedPreset, Random random) {
        this.random = Objects.requireNonNull(random, "random");
        this.particles = new ParticleSystem(this.random);
        this.map = Objects.requireNonNull(map, "map");
        this.speedPreset = Objects.requireNonNull(speedPreset, "speedPreset");
        resetWorld();
        this.status = GameStatus.MENU;
    }

    public void startGame(GameMap selectedMap, SpeedPreset selectedSpeed) {
        this.map = Objects.requireNonNull(selectedMap, "selectedMap");
        this.speedPreset = Objects.requireNonNull(selectedSpeed, "selectedSpeed");
        resetWorld();
        this.status = GameStatus.PLAYING;
    }

    public void restart() {
        resetWorld();
        this.status = GameStatus.PLAYING;
    }

    public void togglePause() {
        if (status == GameStatus.PLAYING) {
            status = GameStatus.PAUSED;
        } else if (status == GameStatus.PAUSED) {
            status = GameStatus.PLAYING;
        }
    }

    public void returnToMenu() {
        this.status = GameStatus.MENU;
        inputBuffer.clear();
    }

    public void queueDirection(Direction dir) {
        if (status == GameStatus.PLAYING && snake != null) {
            inputBuffer.offer(dir, snake.direction());
        }
    }

    public List<GameEvent> advanceTime(double dtSeconds) {
        double clampedDt = Math.min(Math.max(dtSeconds, 0.0), MAX_FRAME_DELTA_SECONDS);
        particles.update(clampedDt);

        if (status != GameStatus.PLAYING) {
            return Collections.emptyList();
        }

        if (bonusFood != null) {
            bonusFood.tickTimer(clampedDt);
            if (bonusFood.isExpired()) {
                bonusFood = null;
            }
        }

        List<GameEvent> events = new ArrayList<>();
        accumulatorSeconds += clampedDt;

        while (status == GameStatus.PLAYING) {
            double tickDuration = 1.0 / effectiveCellsPerSecond();
            if (accumulatorSeconds < tickDuration) {
                break;
            }
            accumulatorSeconds -= tickDuration;
            events.addAll(stepTick());
        }

        return events;
    }

    public List<GameEvent> stepTick() {
        if (status != GameStatus.PLAYING) {
            return Collections.emptyList();
        }

        List<GameEvent> events = new ArrayList<>();
        Direction nextDir = inputBuffer.pollNext(snake.direction());
        snake.setDirection(nextDir);

        GridPoint candidate = snake.head().translate(nextDir);
        if (map.wrapAround()) {
            candidate = new GridPoint(
                    Math.floorMod(candidate.x(), map.width()),
                    Math.floorMod(candidate.y(), map.height())
            );
        } else if (!map.isInside(candidate)) {
            triggerGameOver(events);
            return events;
        }

        if (!map.isWalkable(candidate)) {
            triggerGameOver(events);
            return events;
        }

        GridPoint resolvedHead = candidate;
        boolean teleportedThisTick = false;
        if (map.tileAt(candidate) == TileType.PORTAL && !justTeleported) {
            Optional<GridPoint> destination = map.findPortalDestination(candidate);
            if (destination.isPresent()) {
                resolvedHead = destination.get();
                teleportedThisTick = true;
            }
        }

        boolean ateRegular = regularFood != null && regularFood.position().equals(resolvedHead);
        boolean ateBonus = bonusFood != null && bonusFood.position().equals(resolvedHead);
        boolean willGrow = ateRegular || ateBonus;

        boolean entryHit = !candidate.equals(resolvedHead)
                && (willGrow ? snake.occupies(candidate) : snake.occupiesExcludingTail(candidate));
        boolean exitHit = willGrow
                ? snake.occupies(resolvedHead)
                : snake.occupiesExcludingTail(resolvedHead);
        if (entryHit || exitHit) {
            triggerGameOver(events);
            return events;
        }

        justTeleported = teleportedThisTick;
        if (teleportedThisTick) {
            events.add(GameEvent.PORTAL_USED);
            particles.emitBurst(candidate.x() + 0.5, candidate.y() + 0.5, map.theme().accent(), 10, 3.2);
            particles.emitBurst(resolvedHead.x() + 0.5, resolvedHead.y() + 0.5, map.theme().accent(), 14, 3.8);
        }

        snake.advance(resolvedHead, willGrow);

        TileType activeTile = map.tileAt(resolvedHead);
        if (activeTile == TileType.ICE) {
            events.add(GameEvent.ICE_BOOST);
            particles.emitTrail(resolvedHead.x() + 0.5, resolvedHead.y() + 0.5, new Color(186, 230, 253));
        } else if (activeTile == TileType.SAND) {
            particles.emitTrail(resolvedHead.x() + 0.5, resolvedHead.y() + 0.5, new Color(253, 186, 116));
        }

        if (ateBonus) {
            score += BONUS_FOOD_POINTS;
            bonusFood = null;
            events.add(GameEvent.BONUS_EATEN);
            particles.emitBurst(resolvedHead.x() + 0.5, resolvedHead.y() + 0.5, new Color(250, 204, 21), 22, 4.4);
        }

        if (ateRegular) {
            score += REGULAR_FOOD_POINTS;
            regularFoodsEaten++;
            events.add(GameEvent.FOOD_EATEN);
            particles.emitBurst(resolvedHead.x() + 0.5, resolvedHead.y() + 0.5, new Color(248, 113, 113), 14, 3.5);

            regularFood = spawnFood(Food.Kind.REGULAR);
            if (regularFood == null) {
                status = GameStatus.VICTORY;
                accumulatorSeconds = 0.0;
                events.add(GameEvent.VICTORY);
                particles.emitBurst(resolvedHead.x() + 0.5, resolvedHead.y() + 0.5, new Color(74, 222, 128), 32, 5.0);
                return events;
            }

            if (regularFoodsEaten % BONUS_SPAWN_INTERVAL == 0 && bonusFood == null) {
                bonusFood = spawnFood(Food.Kind.BONUS);
            }
        }

        return events;
    }

    private void triggerGameOver(List<GameEvent> events) {
        status = GameStatus.GAME_OVER;
        accumulatorSeconds = 0.0;
        events.add(GameEvent.GAME_OVER);
        if (snake != null) {
            GridPoint h = snake.head();
            particles.emitBurst(h.x() + 0.5, h.y() + 0.5, new Color(239, 68, 68), 24, 4.2);
        }
    }

    private void resetWorld() {
        inputBuffer.clear();
        particles.clear();
        this.snake = new Snake(map.spawnSegments(), map.spawnDirection());
        this.score = 0;
        this.regularFoodsEaten = 0;
        this.accumulatorSeconds = 0.0;
        this.justTeleported = false;
        this.bonusFood = null;
        this.regularFood = spawnFood(Food.Kind.REGULAR);
    }

    private Food spawnFood(Food.Kind kind) {
        List<GridPoint> candidates = new ArrayList<>();
        for (GridPoint tile : map.allWalkableTiles()) {
            if (map.tileAt(tile) == TileType.PORTAL) {
                continue;
            }
            if (snake.occupies(tile)) {
                continue;
            }
            if (kind == Food.Kind.BONUS && regularFood != null && regularFood.position().equals(tile)) {
                continue;
            }
            if (kind == Food.Kind.REGULAR && bonusFood != null && bonusFood.position().equals(tile)) {
                continue;
            }
            candidates.add(tile);
        }
        if (candidates.isEmpty()) {
            return null;
        }
        GridPoint chosen = candidates.get(random.nextInt(candidates.size()));
        double duration = kind == Food.Kind.BONUS ? BONUS_DURATION_SECONDS : 0.0;
        return new Food(chosen, kind, duration);
    }

    void setFoodForTest(Food regular, Food bonus) {
        this.regularFood = regular;
        this.bonusFood = bonus;
    }

    void respawnRegularFoodForTest() {
        this.regularFood = spawnFood(Food.Kind.REGULAR);
    }

    public GameStatus status() {
        return status;
    }

    public GameMap map() {
        return map;
    }

    public SpeedPreset speedPreset() {
        return speedPreset;
    }

    public Snake snake() {
        return snake;
    }

    public Food regularFood() {
        return regularFood;
    }

    public Food bonusFood() {
        return bonusFood;
    }

    public int score() {
        return score;
    }

    public int regularFoodsEaten() {
        return regularFoodsEaten;
    }

    public double interpolationAlpha() {
        if (status != GameStatus.PLAYING && status != GameStatus.PAUSED) {
            return 1.0;
        }
        double tickDuration = 1.0 / effectiveCellsPerSecond();
        return Math.max(0.0, Math.min(1.0, accumulatorSeconds / tickDuration));
    }

    public TileType activeTerrainTile() {
        return snake == null ? TileType.FLOOR : map.tileAt(snake.head());
    }

    public double effectiveCellsPerSecond() {
        double base = speedPreset.effectiveCellsPerSecond(regularFoodsEaten);
        double multiplier = snake == null ? 1.0 : map.speedMultiplierAt(snake.head());
        return base * multiplier;
    }

    public ParticleSystem particles() {
        return particles;
    }
}
