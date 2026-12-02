package com.snake25d.model;

import com.snake25d.TestRunner;

import java.util.List;

public final class CoreModelTest {
    private CoreModelTest() {
    }

    public static void runAll() {
        TestRunner.test("testDirectionOppositesAndDeltas", CoreModelTest::testDirectionOppositesAndDeltas);
        TestRunner.test("testSpeedPresetRampAndCap", CoreModelTest::testSpeedPresetRampAndCap);
        TestRunner.test("testSnakeAdvanceTracksPreviousSegmentsAndGrowth", CoreModelTest::testSnakeAdvanceTracksPreviousSegmentsAndGrowth);
        TestRunner.test("testBonusFoodTimerExpiresAtZero", CoreModelTest::testBonusFoodTimerExpiresAtZero);
    }

    private static void testDirectionOppositesAndDeltas() {
        TestRunner.assertTrue(Direction.UP.isOpposite(Direction.DOWN), "UP opposite DOWN");
        TestRunner.assertTrue(Direction.LEFT.isOpposite(Direction.RIGHT), "LEFT opposite RIGHT");
        TestRunner.assertFalse(Direction.UP.isOpposite(Direction.LEFT), "UP not opposite LEFT");
        TestRunner.assertEquals(0, Direction.UP.dx(), "UP dx");
        TestRunner.assertEquals(-1, Direction.UP.dy(), "UP dy");
        TestRunner.assertEquals(1, Direction.RIGHT.dx(), "RIGHT dx");
        TestRunner.assertEquals(0, Direction.RIGHT.dy(), "RIGHT dy");

        GridPoint origin = new GridPoint(5, 5);
        TestRunner.assertEquals(new GridPoint(6, 5), origin.translate(Direction.RIGHT), "translate RIGHT");
        TestRunner.assertEquals(1, origin.manhattanDistance(new GridPoint(6, 5)), "manhattanDistance");
    }

    private static void testSpeedPresetRampAndCap() {
        TestRunner.assertNear(5.5, SpeedPreset.RELAXED.effectiveCellsPerSecond(0), 1e-6, "RELAXED base");
        TestRunner.assertNear(5.5, SpeedPreset.RELAXED.effectiveCellsPerSecond(1), 1e-6, "RELAXED after 1 food");
        TestRunner.assertNear(5.65, SpeedPreset.RELAXED.effectiveCellsPerSecond(2), 1e-6, "RELAXED after 2 foods");
        TestRunner.assertNear(8.0, SpeedPreset.RELAXED.effectiveCellsPerSecond(200), 1e-6, "RELAXED cap");

        TestRunner.assertNear(7.5, SpeedPreset.STANDARD.effectiveCellsPerSecond(0), 1e-6, "STANDARD base");
        TestRunner.assertNear(11.0, SpeedPreset.STANDARD.effectiveCellsPerSecond(200), 1e-6, "STANDARD cap");

        TestRunner.assertNear(10.0, SpeedPreset.CHALLENGE.effectiveCellsPerSecond(0), 1e-6, "CHALLENGE base");
        TestRunner.assertNear(14.5, SpeedPreset.CHALLENGE.effectiveCellsPerSecond(200), 1e-6, "CHALLENGE cap");
    }

    private static void testSnakeAdvanceTracksPreviousSegmentsAndGrowth() {
        List<GridPoint> initial = List.of(
                new GridPoint(5, 5),
                new GridPoint(4, 5),
                new GridPoint(3, 5)
        );
        Snake snake = new Snake(initial, Direction.RIGHT);
        TestRunner.assertEquals(3, snake.length(), "initial length");
        TestRunner.assertEquals(new GridPoint(5, 5), snake.head(), "initial head");
        TestRunner.assertEquals(new GridPoint(3, 5), snake.tail(), "initial tail");
        TestRunner.assertTrue(snake.occupies(new GridPoint(3, 5)), "occupies tail");
        TestRunner.assertFalse(snake.occupiesExcludingTail(new GridPoint(3, 5)), "occupiesExcludingTail ignores tail");
        TestRunner.assertTrue(snake.occupiesExcludingTail(new GridPoint(4, 5)), "occupiesExcludingTail checks body");

        snake.advance(new GridPoint(6, 5), false);
        TestRunner.assertEquals(3, snake.length(), "length unchanged without growth");
        TestRunner.assertEquals(new GridPoint(6, 5), snake.head(), "new head");
        TestRunner.assertEquals(new GridPoint(4, 5), snake.tail(), "new tail");
        TestRunner.assertEquals(initial, snake.previousSegments(), "previousSegments recorded");

        snake.advance(new GridPoint(7, 5), true);
        TestRunner.assertEquals(4, snake.length(), "length increments on growth");
        TestRunner.assertEquals(new GridPoint(7, 5), snake.head(), "grown head");
        TestRunner.assertEquals(new GridPoint(4, 5), snake.tail(), "grown tail kept");
        TestRunner.assertEquals(4, snake.previousSegments().size(), "previousSegments matches grown size");
    }

    private static void testBonusFoodTimerExpiresAtZero() {
        Food regular = new Food(new GridPoint(2, 2), Food.Kind.REGULAR, 0.0);
        TestRunner.assertFalse(regular.isBonus(), "regular is not bonus");
        TestRunner.assertFalse(regular.isExpired(), "regular never expires");

        Food bonus = new Food(new GridPoint(8, 8), Food.Kind.BONUS, 7.0);
        TestRunner.assertTrue(bonus.isBonus(), "bonus flag");
        TestRunner.assertNear(7.0, bonus.maxSeconds(), 1e-6, "maxSeconds");
        bonus.tickTimer(3.5);
        TestRunner.assertNear(3.5, bonus.remainingSeconds(), 1e-6, "remaining after 3.5s");
        TestRunner.assertFalse(bonus.isExpired(), "not expired at 3.5s");
        bonus.tickTimer(3.5);
        TestRunner.assertTrue(bonus.isExpired(), "expired at 0s");
    }
}
