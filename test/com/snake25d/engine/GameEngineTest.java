package com.snake25d.engine;

import com.snake25d.TestRunner;
import com.snake25d.map.GameMap;
import com.snake25d.map.MapRegistry;
import com.snake25d.model.Direction;
import com.snake25d.model.Food;
import com.snake25d.model.GameStatus;
import com.snake25d.model.GridPoint;
import com.snake25d.model.SpeedPreset;
import com.snake25d.model.TileType;

import java.util.List;
import java.util.Random;

public final class GameEngineTest {
    private GameEngineTest() {
    }

    public static void runAll() {
        TestRunner.test("testRapidUturnBurstQueuesAtMostTwoValidTurns", GameEngineTest::testRapidUturnBurstQueuesAtMostTwoValidTurns);
        TestRunner.test("testClassicMeadowWrapAround", GameEngineTest::testClassicMeadowWrapAround);
        TestRunner.test("testClosedMapWallCollisionTriggersGameOver", GameEngineTest::testClosedMapWallCollisionTriggersGameOver);
        TestRunner.test("testVacatingTailIsLegalWhenNotGrowingButFatalWhenGrowing", GameEngineTest::testVacatingTailIsLegalWhenNotGrowingButFatalWhenGrowing);
        TestRunner.test("testRegularFoodAndBonusFoodScoringAndTiming", GameEngineTest::testRegularFoodAndBonusFoodScoringAndTiming);
        TestRunner.test("testFoodNeverSpawnsOnWallsPortalsOrSnake", GameEngineTest::testFoodNeverSpawnsOnWallsPortalsOrSnake);
        TestRunner.test("testIceSpeedBoostAndSandSlowAffectTickRate", GameEngineTest::testIceSpeedBoostAndSandSlowAffectTickRate);
        TestRunner.test("testPortalSuppressesRetriggerAndDetectsBlockedExit", GameEngineTest::testPortalSuppressesRetriggerAndDetectsBlockedExit);
        TestRunner.test("testLargeFrameDeltaClampedToPreventUnfairJumps", GameEngineTest::testLargeFrameDeltaClampedToPreventUnfairJumps);
        TestRunner.test("testBoardFullTriggersVictory", GameEngineTest::testBoardFullTriggersVictory);
        TestRunner.test("testPortalEntryBodyCollisionAndNoPrematurePortalEvent", GameEngineTest::testPortalEntryBodyCollisionAndNoPrematurePortalEvent);
        TestRunner.test("testPausePreservesInterpolationAlpha", GameEngineTest::testPausePreservesInterpolationAlpha);
    }

    private static void testRapidUturnBurstQueuesAtMostTwoValidTurns() {
        GameEngine engine = new GameEngine(MapRegistry.byId("classic_meadow"), SpeedPreset.STANDARD, new Random(1));
        engine.startGame(MapRegistry.byId("classic_meadow"), SpeedPreset.STANDARD);
        // Heading RIGHT at (5, 8)
        engine.queueDirection(Direction.LEFT);  // immediate opposite -> ignored
        engine.queueDirection(Direction.DOWN);  // queued #1
        engine.queueDirection(Direction.LEFT);  // queued #2 (valid relative to DOWN)
        engine.queueDirection(Direction.UP);    // 3rd queued -> ignored (cap 2)

        engine.stepTick();
        TestRunner.assertEquals(Direction.DOWN, engine.snake().direction(), "tick 1 turns DOWN");
        TestRunner.assertEquals(new GridPoint(5, 9), engine.snake().head(), "tick 1 pos");

        engine.stepTick();
        TestRunner.assertEquals(Direction.LEFT, engine.snake().direction(), "tick 2 turns LEFT");
        TestRunner.assertEquals(new GridPoint(4, 9), engine.snake().head(), "tick 2 pos");

        engine.stepTick();
        TestRunner.assertEquals(Direction.LEFT, engine.snake().direction(), "tick 3 stays LEFT (3rd press ignored)");
        TestRunner.assertEquals(GameStatus.PLAYING, engine.status(), "still playing without self-collision");
    }

    private static void testClassicMeadowWrapAround() {
        GameMap wrapMap = GameMap.fromAscii(
                "test_wrap", "Wrap", "Wrap", "Wrap", true,
                MapRegistry.defaultMap().theme(),
                List.of(new GridPoint(21, 5), new GridPoint(20, 5), new GridPoint(19, 5)),
                Direction.RIGHT,
                blankRows(22, 16)
        );
        GameEngine engine = new GameEngine(wrapMap, SpeedPreset.STANDARD, new Random(2));
        engine.startGame(wrapMap, SpeedPreset.STANDARD);
        engine.stepTick();

        TestRunner.assertEquals(GameStatus.PLAYING, engine.status(), "wrap-around stays PLAYING");
        TestRunner.assertEquals(new GridPoint(0, 5), engine.snake().head(), "wrapped to x=0");
    }

    private static void testClosedMapWallCollisionTriggersGameOver() {
        GameMap closedMap = GameMap.fromAscii(
                "test_closed", "Closed", "Closed", "Closed", false,
                MapRegistry.defaultMap().theme(),
                List.of(new GridPoint(4, 2), new GridPoint(3, 2), new GridPoint(2, 2)),
                Direction.RIGHT,
                new String[]{
                        "......",
                        "......",
                        ".....#",
                        "......"
                }
        );
        GameEngine engine = new GameEngine(closedMap, SpeedPreset.STANDARD, new Random(3));
        engine.startGame(closedMap, SpeedPreset.STANDARD);
        List<GameEvent> events = engine.stepTick();

        TestRunner.assertEquals(GameStatus.GAME_OVER, engine.status(), "wall hit -> GAME_OVER");
        TestRunner.assertTrue(events.contains(GameEvent.GAME_OVER), "emits GAME_OVER event");
    }

    private static void testVacatingTailIsLegalWhenNotGrowingButFatalWhenGrowing() {
        // 2x2 snake loop: head(1,1) heading UP toward tail(1,0)
        // segments: (1,1), (0,1), (0,0), (1,0)
        GameMap smallOpen = GameMap.fromAscii(
                "test_tail", "Tail", "Tail", "Tail", false,
                MapRegistry.defaultMap().theme(),
                List.of(new GridPoint(1, 1), new GridPoint(0, 1), new GridPoint(0, 0), new GridPoint(1, 0)),
                Direction.UP,
                new String[]{
                        "....",
                        "....",
                        "....",
                        "...."
                }
        );
        GameEngine engine = new GameEngine(smallOpen, SpeedPreset.STANDARD, new Random(4));
        engine.startGame(smallOpen, SpeedPreset.STANDARD);
        // Ensure food is NOT at (1,0)
        engine.setFoodForTest(new Food(new GridPoint(3, 3), Food.Kind.REGULAR, 0.0), null);
        engine.stepTick();
        TestRunner.assertEquals(GameStatus.PLAYING, engine.status(), "stepping into vacating tail is legal");
        TestRunner.assertEquals(new GridPoint(1, 0), engine.snake().head(), "head moved onto old tail");

        // Now test growing onto tail: reset and place food on (1,0) — wait: food cannot normally be on tail,
        // so simulate pending growth from previous tick or 5-segment loop where head steps onto tail while growing.
        // Better: verify via a 2-step scenario where head eats food at (2,1) (doesn't happen on tail) OR
        // test that stepping into non-tail body segment (0,0) while heading LEFT from (1,0) triggers GAME_OVER,
        // and stepping onto tail while food is on tail (forced via test hook) triggers GAME_OVER!
        engine.restart();
        engine.setFoodForTest(new Food(new GridPoint(1, 0), Food.Kind.REGULAR, 0.0), null);
        engine.stepTick();
        TestRunner.assertEquals(GameStatus.GAME_OVER, engine.status(), "growing onto occupied tail triggers GAME_OVER");
    }

    private static void testRegularFoodAndBonusFoodScoringAndTiming() {
        GameMap open = MapRegistry.byId("classic_meadow");
        GameEngine engine = new GameEngine(open, SpeedPreset.STANDARD, new Random(5));
        engine.startGame(open, SpeedPreset.STANDARD);

        for (int i = 0; i < 5; i++) {
            GridPoint next = engine.snake().head().translate(engine.snake().direction());
            engine.setFoodForTest(new Food(next, Food.Kind.REGULAR, 0.0), engine.bonusFood());
            List<GameEvent> ev = engine.stepTick();
            TestRunner.assertTrue(ev.contains(GameEvent.FOOD_EATEN), "emits FOOD_EATEN on meal " + (i + 1));
        }

        TestRunner.assertEquals(50, engine.score(), "5 regular foods = 50 points");
        TestRunner.assertEquals(5, engine.regularFoodsEaten(), "regularFoodsEaten == 5");
        TestRunner.assertNotNull(engine.bonusFood(), "bonus food spawns after 5 regular foods");
        TestRunner.assertNear(7.0, engine.bonusFood().remainingSeconds(), 1e-6, "bonus food starts with 7.0s");

        // Eat bonus food
        GridPoint next = engine.snake().head().translate(engine.snake().direction());
        engine.setFoodForTest(new Food(new GridPoint(0, 0), Food.Kind.REGULAR, 0.0),
                new Food(next, Food.Kind.BONUS, 7.0));
        List<GameEvent> bonusEvents = engine.stepTick();
        TestRunner.assertTrue(bonusEvents.contains(GameEvent.BONUS_EATEN), "emits BONUS_EATEN");
        TestRunner.assertEquals(80, engine.score(), "score = 50 + 30");
        TestRunner.assertNull(engine.bonusFood(), "bonus food cleared after eating");

        // Verify bonus food expiration
        engine.setFoodForTest(new Food(new GridPoint(0, 0), Food.Kind.REGULAR, 0.0),
                new Food(new GridPoint(1, 1), Food.Kind.BONUS, 0.08));
        engine.advanceTime(0.09);
        TestRunner.assertNull(engine.bonusFood(), "bonus food expires after timer runs out");
    }

    private static void testFoodNeverSpawnsOnWallsPortalsOrSnake() {
        GameMap portalMap = MapRegistry.byId("portal_temple");
        GameEngine engine = new GameEngine(portalMap, SpeedPreset.STANDARD, new Random(42));
        engine.startGame(portalMap, SpeedPreset.STANDARD);

        for (int i = 0; i < 50; i++) {
            engine.respawnRegularFoodForTest();
            Food f = engine.regularFood();
            TestRunner.assertNotNull(f, "food spawned #" + i);
            GridPoint pos = f.position();
            TestRunner.assertTrue(portalMap.isWalkable(pos), "food walkable #" + i);
            TestRunner.assertTrue(portalMap.tileAt(pos) != TileType.PORTAL, "food not on portal #" + i);
            TestRunner.assertFalse(engine.snake().occupies(pos), "food not on snake #" + i);
        }
    }

    private static void testIceSpeedBoostAndSandSlowAffectTickRate() {
        GameMap iceMap = GameMap.fromAscii(
                "test_ice", "Ice", "Ice", "Ice", false,
                MapRegistry.byId("frost_glacier").theme(),
                List.of(new GridPoint(2, 1), new GridPoint(1, 1), new GridPoint(0, 1)),
                Direction.RIGHT,
                new String[]{
                        "......",
                        "...I..",
                        "......"
                }
        );
        GameEngine iceEngine = new GameEngine(iceMap, SpeedPreset.STANDARD, new Random(7));
        iceEngine.startGame(iceMap, SpeedPreset.STANDARD);
        TestRunner.assertNear(7.5, iceEngine.effectiveCellsPerSecond(), 1e-6, "base STANDARD speed on floor");
        iceEngine.stepTick(); // head now at (3,1) which is ICE
        TestRunner.assertEquals(TileType.ICE, iceEngine.activeTerrainTile(), "active tile ICE");
        TestRunner.assertNear(7.5 * 1.45, iceEngine.effectiveCellsPerSecond(), 1e-6, "ICE speed * 1.45");

        GameMap sandMap = GameMap.fromAscii(
                "test_sand", "Sand", "Sand", "Sand", false,
                MapRegistry.byId("amber_desert").theme(),
                List.of(new GridPoint(2, 1), new GridPoint(1, 1), new GridPoint(0, 1)),
                Direction.RIGHT,
                new String[]{
                        "......",
                        "...S..",
                        "......"
                }
        );
        GameEngine sandEngine = new GameEngine(sandMap, SpeedPreset.STANDARD, new Random(8));
        sandEngine.startGame(sandMap, SpeedPreset.STANDARD);
        sandEngine.stepTick(); // head now at (3,1) which is SAND
        TestRunner.assertEquals(TileType.SAND, sandEngine.activeTerrainTile(), "active tile SAND");
        TestRunner.assertNear(7.5 * 0.65, sandEngine.effectiveCellsPerSecond(), 1e-6, "SAND speed * 0.65");
    }

    private static void testPortalSuppressesRetriggerAndDetectsBlockedExit() {
        GameMap portalMap = GameMap.fromAscii(
                "test_portal", "Portal", "Portal", "Portal", false,
                MapRegistry.byId("portal_temple").theme(),
                List.of(new GridPoint(2, 1), new GridPoint(1, 1), new GridPoint(0, 1)),
                Direction.RIGHT,
                new String[]{
                        "..........",
                        "...A......",
                        "..........",
                        "......B...",
                        ".........."
                }
        );
        GameEngine engine = new GameEngine(portalMap, SpeedPreset.STANDARD, new Random(9));
        engine.startGame(portalMap, SpeedPreset.STANDARD);
        engine.setFoodForTest(new Food(new GridPoint(9, 4), Food.Kind.REGULAR, 0.0), null);

        List<GameEvent> ev1 = engine.stepTick(); // enters A(3,1) -> teleports to B(6,3)
        TestRunner.assertTrue(ev1.contains(GameEvent.PORTAL_USED), "emits PORTAL_USED");
        TestRunner.assertEquals(new GridPoint(6, 3), engine.snake().head(), "teleported to portal B");

        List<GameEvent> ev2 = engine.stepTick(); // exits B heading RIGHT to (7,3) without bouncing back to A
        TestRunner.assertFalse(ev2.contains(GameEvent.PORTAL_USED), "does not re-trigger portal on exit");
        TestRunner.assertEquals(new GridPoint(7, 3), engine.snake().head(), "moved out of portal B to (7,3)");

        // Test blocked portal exit (snake body occupies portal B)
        GameMap blockedExitMap = GameMap.fromAscii(
                "test_portal_blocked", "Blocked", "Blocked", "Blocked", false,
                MapRegistry.byId("portal_temple").theme(),
                // head at (2,1) heading RIGHT into A(3,1); body occupies B(2,2) as non-tail segment
                List.of(new GridPoint(2, 1), new GridPoint(2, 2), new GridPoint(1, 2), new GridPoint(0, 2)),
                Direction.RIGHT,
                new String[]{
                        "......",
                        "...A..",
                        "..B...",
                        "......"
                }
        );
        GameEngine blockedEngine = new GameEngine(blockedExitMap, SpeedPreset.STANDARD, new Random(10));
        blockedEngine.startGame(blockedExitMap, SpeedPreset.STANDARD);
        blockedEngine.setFoodForTest(new Food(new GridPoint(5, 3), Food.Kind.REGULAR, 0.0), null);
        List<GameEvent> evBlocked = blockedEngine.stepTick();
        TestRunner.assertEquals(GameStatus.GAME_OVER, blockedEngine.status(), "blocked portal exit -> GAME_OVER");
        TestRunner.assertTrue(evBlocked.contains(GameEvent.GAME_OVER), "emits GAME_OVER on blocked exit");
    }

    private static void testLargeFrameDeltaClampedToPreventUnfairJumps() {
        GameEngine engine = new GameEngine(MapRegistry.byId("classic_meadow"), SpeedPreset.RELAXED, new Random(11));
        engine.startGame(MapRegistry.byId("classic_meadow"), SpeedPreset.RELAXED);
        GridPoint startHead = engine.snake().head();
        // RELAXED = 5.5 cells/s => tickDuration ~ 0.1818s. Clamping dt=5.0 to 0.10s means 0 ticks advance!
        engine.advanceTime(5.0);
        TestRunner.assertEquals(startHead, engine.snake().head(), "dt=5.0s clamped to <=0.10s prevents multi-cell jump");
        TestRunner.assertEquals(GameStatus.PLAYING, engine.status(), "still playing after large dt spike");
    }

    private static void testBoardFullTriggersVictory() {
        // 4 walkable tiles total, snake occupies 3, food on the 4th -> eating fills board -> VICTORY
        GameMap tinyMap = GameMap.fromAscii(
                "test_victory", "Victory", "Victory", "Victory", false,
                MapRegistry.defaultMap().theme(),
                List.of(new GridPoint(2, 0), new GridPoint(1, 0), new GridPoint(0, 0)),
                Direction.RIGHT,
                new String[]{
                        "...."
                }
        );
        GameEngine engine = new GameEngine(tinyMap, SpeedPreset.STANDARD, new Random(12));
        engine.startGame(tinyMap, SpeedPreset.STANDARD);
        TestRunner.assertEquals(new GridPoint(3, 0), engine.regularFood().position(), "only remaining cell has food");

        List<GameEvent> events = engine.stepTick();
        TestRunner.assertEquals(GameStatus.VICTORY, engine.status(), "filling all walkable tiles -> VICTORY");
        TestRunner.assertTrue(events.contains(GameEvent.VICTORY), "emits VICTORY event");
    }

    private static void testPortalEntryBodyCollisionAndNoPrematurePortalEvent() {
        // Case 1: Entry portal A(2,1) is occupied by snake's own non-tail body segment; head(1,1) heading RIGHT into A
        GameMap entryBlockedMap = GameMap.fromAscii(
                "test_portal_entry_blocked", "EntryBlocked", "EntryBlocked", "EntryBlocked", false,
                MapRegistry.byId("portal_temple").theme(),
                List.of(new GridPoint(1, 1), new GridPoint(1, 2), new GridPoint(2, 2), new GridPoint(2, 1), new GridPoint(3, 1)),
                Direction.RIGHT,
                new String[]{
                        "......",
                        "..A...",
                        "......",
                        "....B."
                }
        );
        GameEngine entryEngine = new GameEngine(entryBlockedMap, SpeedPreset.STANDARD, new Random(20));
        entryEngine.startGame(entryBlockedMap, SpeedPreset.STANDARD);
        entryEngine.setFoodForTest(new Food(new GridPoint(5, 0), Food.Kind.REGULAR, 0.0), null);
        List<GameEvent> entryEvents = entryEngine.stepTick();
        TestRunner.assertEquals(GameStatus.GAME_OVER, entryEngine.status(), "entry portal occupied by own body -> GAME_OVER");
        TestRunner.assertFalse(entryEvents.contains(GameEvent.PORTAL_USED), "blocked entry portal must not emit PORTAL_USED");

        // Case 2: Exit portal B(2,2) is occupied by own body -> must emit GAME_OVER without PORTAL_USED
        GameMap exitBlockedMap = GameMap.fromAscii(
                "test_portal_exit_blocked", "ExitBlocked", "ExitBlocked", "ExitBlocked", false,
                MapRegistry.byId("portal_temple").theme(),
                List.of(new GridPoint(2, 1), new GridPoint(2, 2), new GridPoint(1, 2), new GridPoint(0, 2)),
                Direction.RIGHT,
                new String[]{
                        "......",
                        "...A..",
                        "..B...",
                        "......"
                }
        );
        GameEngine exitEngine = new GameEngine(exitBlockedMap, SpeedPreset.STANDARD, new Random(21));
        exitEngine.startGame(exitBlockedMap, SpeedPreset.STANDARD);
        exitEngine.setFoodForTest(new Food(new GridPoint(5, 3), Food.Kind.REGULAR, 0.0), null);
        List<GameEvent> exitEvents = exitEngine.stepTick();
        TestRunner.assertEquals(GameStatus.GAME_OVER, exitEngine.status(), "blocked exit portal -> GAME_OVER");
        TestRunner.assertFalse(exitEvents.contains(GameEvent.PORTAL_USED), "blocked exit portal must not emit PORTAL_USED");
    }

    private static void testPausePreservesInterpolationAlpha() {
        GameEngine engine = new GameEngine(MapRegistry.byId("classic_meadow"), SpeedPreset.RELAXED, new Random(22));
        engine.startGame(MapRegistry.byId("classic_meadow"), SpeedPreset.RELAXED);
        engine.advanceTime(0.09); // ~half of 0.1818s tick
        double alphaBeforePause = engine.interpolationAlpha();
        TestRunner.assertTrue(alphaBeforePause > 0.3 && alphaBeforePause < 0.7, "mid-tick alpha before pause");

        engine.togglePause();
        TestRunner.assertNear(alphaBeforePause, engine.interpolationAlpha(), 1e-6, "PAUSED preserves exact interpolationAlpha");
    }

    private static String[] blankRows(int width, int height) {
        String row = ".".repeat(width);
        String[] rows = new String[height];
        for (int i = 0; i < height; i++) {
            rows[i] = row;
        }
        return rows;
    }
}
