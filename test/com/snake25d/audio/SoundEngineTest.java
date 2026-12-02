package com.snake25d.audio;

import com.snake25d.TestRunner;

public final class SoundEngineTest {
    private SoundEngineTest() {
    }

    public static void runAll() {
        TestRunner.test("testSynthesizePcmGeneratesValidAudioForAllEffects", SoundEngineTest::testSynthesizePcmGeneratesValidAudioForAllEffects);
        TestRunner.test("testMuteToggleAndSafePlay", SoundEngineTest::testMuteToggleAndSafePlay);
        TestRunner.test("testSweepEnvelopeHasNoDiscontinuityClick", SoundEngineTest::testSweepEnvelopeHasNoDiscontinuityClick);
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

    private static void testSweepEnvelopeHasNoDiscontinuityClick() {
        byte[] pcm = SoundEngine.synthesizePcm(SoundEffect.GAME_OVER);
        int totalSamples = pcm.length / 2;
        int boundary = (int) (totalSamples * 0.12);
        int window = 120; // ~2.7ms window on each side of the attack/decay boundary

        int peakBefore = 0;
        for (int i = Math.max(0, boundary - window); i < boundary; i++) {
            int s = Math.abs((short) ((pcm[i * 2] & 0xFF) | (pcm[i * 2 + 1] << 8)));
            peakBefore = Math.max(peakBefore, s);
        }
        int peakAfter = 0;
        for (int i = boundary; i < Math.min(totalSamples, boundary + window); i++) {
            int s = Math.abs((short) ((pcm[i * 2] & 0xFF) | (pcm[i * 2 + 1] << 8)));
            peakAfter = Math.max(peakAfter, s);
        }
        TestRunner.assertTrue(peakBefore > peakAfter * 0.75,
                "attack envelope must meet decay smoothly at t=0.12 without dipping to zero (before=" + peakBefore + ", after=" + peakAfter + ")");
    }
}
