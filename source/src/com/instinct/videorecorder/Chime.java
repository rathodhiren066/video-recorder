package com.instinct.videorecorder;

/**
 * The "you are centred" chime.
 *
 * Two short notes a fifth apart, low note then high note, so it reads as a small "yes"
 * rather than a machine beep. Each note has an 8 ms attack and an exponential decay, which
 * is what stops it clicking and makes it carry over room noise without being harsh.
 * About 250 ms end to end, short enough not to step on a spoken line.
 */
public final class Chime {
    private static final double LOW_HZ = 880.0;      // A5
    private static final double HIGH_HZ = 1318.51;   // E6, a perfect fifth up

    private Chime() {
    }

    /** Mono 16-bit PCM for the centred tone. */
    public static short[] centred(int sampleRate) {
        int first = samples(90, sampleRate);
        int gap = samples(12, sampleRate);
        int second = samples(150, sampleRate);
        short[] out = new short[first + gap + second];
        note(out, 0, first, LOW_HZ, sampleRate, 0.62d);
        note(out, first + gap, second, HIGH_HZ, sampleRate, 0.70d);
        return out;
    }

    static int samples(int ms, int sampleRate) {
        return (sampleRate * ms) / 1000;
    }

    private static void note(short[] out, int offset, int length, double freq, int sampleRate, double amplitude) {
        double nyquistSafe = 0.9d * sampleRate / 2.0d;
        double f = Math.min(freq, nyquistSafe);
        for (int i = 0; i < length; i++) {
            int index = offset + i;
            if (index >= out.length) {
                return;
            }
            double t = i / (double) sampleRate;
            double body = Math.sin(2.0d * Math.PI * f * t) + 0.32d * Math.sin(4.0d * Math.PI * f * t);
            double value = body * envelope(i, length, sampleRate) * amplitude / 1.32d;
            int mixed = out[index] + (int) Math.round(value * 32767.0d);
            if (mixed > 32767) {
                mixed = 32767;
            }
            if (mixed < -32768) {
                mixed = -32768;
            }
            out[index] = (short) mixed;
        }
    }

    private static double envelope(int i, int length, int sampleRate) {
        int attack = Math.max(1, samples(8, sampleRate));
        int release = Math.max(1, samples(12, sampleRate));
        double rise = i < attack ? (i / (double) attack) : 1.0d;
        int left = length - i;
        double tail = left < release ? (left / (double) release) : 1.0d;
        double fall = Math.exp(-3.2d * (i / (double) Math.max(1, length)));
        return rise * fall * tail;
    }
}
