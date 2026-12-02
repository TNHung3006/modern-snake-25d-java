package com.snake25d.storage;

import com.snake25d.TestRunner;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class HighScoreStoreTest {
    private HighScoreStoreTest() {
    }

    public static void runAll() {
        TestRunner.test("testRecordAndReloadBestScorePerMap", HighScoreStoreTest::testRecordAndReloadBestScorePerMap);
        TestRunner.test("testCorruptLinesIgnoredAndValidScoresLoaded", HighScoreStoreTest::testCorruptLinesIgnoredAndValidScoresLoaded);
    }

    private static void testRecordAndReloadBestScorePerMap() {
        try {
            Path tempRoot = Files.createTempDirectory("snake25d-scores-test");
            Path filePath = tempRoot.resolve("nested").resolve("highscores.properties");

            HighScoreStore store = new HighScoreStore(filePath);
            TestRunner.assertEquals(0, store.getBestScore("classic_meadow"), "initial score 0");
            TestRunner.assertTrue(store.recordScore("classic_meadow", 120), "120 is new record");
            TestRunner.assertFalse(store.recordScore("classic_meadow", 80), "80 does not beat 120");
            TestRunner.assertEquals(120, store.getBestScore("classic_meadow"), "remains 120");
            TestRunner.assertTrue(store.recordScore("classic_meadow", 150), "150 beats 120");
            TestRunner.assertTrue(store.recordScore("portal_temple", 90), "separate map record");

            HighScoreStore reloaded = new HighScoreStore(filePath);
            TestRunner.assertEquals(150, reloaded.getBestScore("classic_meadow"), "reloaded classic_meadow");
            TestRunner.assertEquals(90, reloaded.getBestScore("portal_temple"), "reloaded portal_temple");
            TestRunner.assertEquals(2, reloaded.allScores().size(), "allScores size");

            Files.deleteIfExists(filePath);
            Files.deleteIfExists(filePath.getParent());
            Files.deleteIfExists(tempRoot);
        } catch (Exception e) {
            throw new AssertionError("Unexpected IO failure: " + e.getMessage(), e);
        }
    }

    private static void testCorruptLinesIgnoredAndValidScoresLoaded() {
        try {
            Path tempFile = Files.createTempFile("snake25d-corrupt", ".properties");
            String corruptContent = "# comment\nclassic_meadow=90\nfrost_glacier=abc\namber_desert=-50\nnot_a_pair\n=123\n";
            Files.writeString(tempFile, corruptContent, StandardCharsets.UTF_8);

            HighScoreStore store = new HighScoreStore(tempFile);
            TestRunner.assertEquals(90, store.getBestScore("classic_meadow"), "valid entry loaded");
            TestRunner.assertEquals(0, store.getBestScore("frost_glacier"), "non-numeric ignored");
            TestRunner.assertEquals(0, store.getBestScore("amber_desert"), "negative score ignored");

            Files.deleteIfExists(tempFile);
        } catch (Exception e) {
            throw new AssertionError("Corrupt file should not crash: " + e.getMessage(), e);
        }
    }
}
