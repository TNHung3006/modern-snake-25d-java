package com.snake25d;

import com.snake25d.audio.SoundEngineTest;
import com.snake25d.engine.GameEngineTest;
import com.snake25d.map.MapMechanicsTest;
import com.snake25d.model.CoreModelTest;
import com.snake25d.render.RenderSmokeTest;
import com.snake25d.storage.HighScoreStoreTest;
import com.snake25d.ui.GamePanelWiringTest;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TestRunner {
    private static int passed = 0;
    private static int failed = 0;
    private static final List<String> failures = new ArrayList<>();

    private TestRunner() {
    }

    public static void main(String[] args) {
        runSuite("CoreModelTest", CoreModelTest::runAll);
        runSuite("MapMechanicsTest", MapMechanicsTest::runAll);
        runSuite("GameEngineTest", GameEngineTest::runAll);
        runSuite("HighScoreStoreTest", HighScoreStoreTest::runAll);
        runSuite("SoundEngineTest", SoundEngineTest::runAll);
        runSuite("RenderSmokeTest", RenderSmokeTest::runAll);
        runSuite("GamePanelWiringTest", GamePanelWiringTest::runAll);

        System.out.println();
        System.out.println("========================================");
        System.out.printf("Test Summary: %d passed, %d failed%n", passed, failed);
        System.out.println("========================================");
        if (!failures.isEmpty()) {
            for (String f : failures) {
                System.err.println("FAIL: " + f);
            }
            System.exit(1);
        }
    }

    public static void runSuite(String name, Runnable suite) {
        System.out.println("[SUITE] " + name);
        suite.run();
    }

    public static void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("  [PASS] " + name);
        } catch (Throwable t) {
            failed++;
            String msg = name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage();
            failures.add(msg);
            System.err.println("  [FAIL] " + msg);
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    public static void assertNotNull(Object obj, String message) {
        if (obj == null) {
            throw new AssertionError(message + " (was null)");
        }
    }

    public static void assertNull(Object obj, String message) {
        if (obj != null) {
            throw new AssertionError(message + " (expected null, got=" + obj + ")");
        }
    }

    public static void assertNear(double expected, double actual, double eps, String message) {
        if (Math.abs(expected - actual) > eps) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ", eps=" + eps + ")");
        }
    }
}
