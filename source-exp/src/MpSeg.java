package com.instinct.videorecorder;

import android.content.Context;

/**
 * The MediaPipe selfie segmenter, left out of this build to keep the file small.
 *
 * It never gave a reading on his phone (zero frames for a whole session), so the "the light is
 * behind you" hint it could add was already silent for him. The class keeps the same shape and
 * always reports no reading, which is what it reported in practice.
 */
public final class MpSeg {

    public static final String MODEL = "selfie_segmenter.tflite";

    public static final class Reading {
        public boolean ok;
        public double personFraction;
        public int personLuma;
        public int backgroundLuma;
        public boolean backlit;
        public String reason = "not in this build, left out to keep the file small";
    }

    public volatile boolean ready;
    public volatile String status = "not in this build, left out to keep the file small";
    public volatile long loadMs = -1L;
    public volatile long lastMs = -1L;

    public static MpSeg create(Context ctx) {
        return new MpSeg();
    }

    public Reading measure(int[] gray, int width, int height) {
        return new Reading();
    }
}
