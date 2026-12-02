package com.snake25d.audio;

import com.snake25d.TestRunner;

public final class SoundEngineTest {
    private SoundEngineTest() {
    }

    public static void runAll() {
        TestRunner.test("testSynthesizePcmGeneratesValidAudioForAllEffects", SoundEngineTest::testSynthesizePcmGeneratesValidAudioForAllEffects);
        TestRunner.test("testMuteToggleAndSafePlay", SoundEngineTest::testMuteToggleAndSafePlay);
    }

    private static void testSynthesizePcmGeneratesValidAudioForAllEffects() {
        for (SoundEffect effect : SoundEffect.values()) {
            byte[] pcm = SoundEngine.synthesizePcm(effect);
            TestRunner.assertNotNull(pcm, "PCM non-null for " + effect);
            TestRunner.assertTrue(pcm.length > 0, "PCM non-empty for " + effect);
            TestRunner.assertEquals(0, pcm.length % 2, "16-bit PCM byte length must be even for " + effect);
        }
    }

    private static void testMuteToggleAndSafePlay() {
        SoundEngine engine = new SoundEngine();
        TestRunner.assertFalse(engine.isMuted(), "unmuted by default");
        TestRunner.assertTrue(engine.toggleMute(), "toggleMute -> true");
        TestRunner.assertTrue(engine.isMuted(), "muted after toggle");
        engine.play(SoundEffect.EAT_REGULAR);
        engine.setMuted(false);
        TestRunner.assertFalse(engine.isMuted(), "unmuted after setMuted(false)");
        engine.play(SoundEffect.UI_CLICK);
    }
}
