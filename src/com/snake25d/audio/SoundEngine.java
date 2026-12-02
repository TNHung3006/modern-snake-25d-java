package com.snake25d.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SoundEngine {
    private static final float SAMPLE_RATE = 44_100f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    private final Map<SoundEffect, byte[]> buffers = new EnumMap<>(SoundEffect.class);
    private final ExecutorService executor;
    private volatile boolean muted = false;
    private volatile boolean audioAvailable = true;

    public SoundEngine() {
        for (SoundEffect effect : SoundEffect.values()) {
            buffers.put(effect, synthesizePcm(effect));
        }
        this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "snake25d-audio");
            t.setDaemon(true);
            return t;
        });
    }

    public void play(SoundEffect effect) {
        if (muted || !audioAvailable || effect == null) {
            return;
        }
        byte[] pcm = buffers.get(effect);
        if (pcm == null || pcm.length == 0) {
            return;
        }
        executor.execute(() -> playBlocking(pcm));
    }

    private void playBlocking(byte[] pcm) {
        if (muted || !audioAvailable) {
            return;
        }
        try {
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, FORMAT);
            if (!AudioSystem.isLineSupported(info)) {
                audioAvailable = false;
                return;
            }
            try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
                line.open(FORMAT);
                line.start();
                line.write(pcm, 0, pcm.length);
                line.drain();
                line.stop();
            }
        } catch (Throwable ignored) {
            audioAvailable = false;
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean toggleMute() {
        this.muted = !this.muted;
        return this.muted;
    }

    public static byte[] synthesizePcm(SoundEffect effect) {
        return switch (effect) {
            case EAT_REGULAR -> renderSweep(520.0, 780.0, 0.085, 0.28);
            case EAT_BONUS -> renderArpeggio(new double[]{587.3, 784.0, 1046.5}, 0.065, 0.30);
            case PORTAL -> renderSweep(320.0, 960.0, 0.16, 0.24);
            case GAME_OVER -> renderSweep(300.0, 110.0, 0.28, 0.32);
            case VICTORY -> renderArpeggio(new double[]{523.25, 659.25, 783.99, 1046.5}, 0.085, 0.30);
            case UI_CLICK -> renderSweep(660.0, 740.0, 0.04, 0.18);
        };
    }

    private static byte[] renderSweep(double startHz, double endHz, double durationSec, double volume) {
        int totalSamples = Math.max(1, (int) (SAMPLE_RATE * durationSec));
        byte[] data = new byte[totalSamples * 2];
        double phase = 0.0;
        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / totalSamples;
            double freq = startHz + (endHz - startHz) * t;
            double env = Math.sin(Math.PI * Math.min(1.0, t / 0.12)) * (1.0 - t * 0.85);
            if (t > 0.12) {
                env = 1.0 - ((t - 0.12) / 0.88);
            }
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE;
            double sample = Math.sin(phase) * volume * Math.max(0.0, env);
            writeShortLE(data, i * 2, (short) (sample * Short.MAX_VALUE));
        }
        return data;
    }

    private static byte[] renderArpeggio(double[] notesHz, double noteDurationSec, double volume) {
        int samplesPerNote = Math.max(1, (int) (SAMPLE_RATE * noteDurationSec));
        int totalSamples = samplesPerNote * notesHz.length;
        byte[] data = new byte[totalSamples * 2];
        for (int n = 0; n < notesHz.length; n++) {
            double freq = notesHz[n];
            for (int i = 0; i < samplesPerNote; i++) {
                double t = (double) i / samplesPerNote;
                double env = Math.min(1.0, t / 0.1) * (1.0 - t * 0.75);
                double angle = 2.0 * Math.PI * freq * i / SAMPLE_RATE;
                double wave = (0.75 * Math.sin(angle) + 0.25 * Math.sin(angle * 2.0)) * volume * env;
                int idx = (n * samplesPerNote + i) * 2;
                writeShortLE(data, idx, (short) (wave * Short.MAX_VALUE));
            }
        }
        return data;
    }

    private static void writeShortLE(byte[] buf, int offset, short value) {
        buf[offset] = (byte) (value & 0xFF);
        buf[offset + 1] = (byte) ((value >> 8) & 0xFF);
    }
}
