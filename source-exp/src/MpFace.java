package com.instinct.videorecorder;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

/**
 * The MediaPipe face detector, left out of this build to keep the file small.
 *
 * His own report showed MediaPipe at zero frames for a whole session: on his phone it never
 * produced a single detection, and every frame was judged by ML Kit and the Haar detector instead.
 * Removing it therefore takes away nothing he was using, and takes 22 MB of native libraries and
 * three model files out of the APK. The class stays with the same shape so nothing else changes:
 * it reports itself as not included and every call says no, exactly as it did on his phone.
 */
public final class MpFace {

    public static final String MODEL = "blaze_face_short_range.tflite";
    public static final String FULL_RANGE_MODEL = "blaze_face_full_range.tflite";

    public volatile boolean ready;
    public volatile String status = "not in this build, left out to keep the file small";
    public volatile long loadMs = -1L;
    public volatile long lastMs = -1L;

    public volatile int cropRuns;
    public volatile int cropHits;

    public int[] lastGray;
    public int lastW;
    public int lastH;

    public static MpFace create(Context ctx) {
        return new MpFace();
    }

    public boolean grab(byte[] y, int width, int height, int rotation) {
        return false;
    }

    public List<Tracker.Det> detect(byte[] y, int width, int height, int rotation) {
        return new ArrayList<Tracker.Det>();
    }

    public List<Tracker.Det> detectCentreCrop(byte[] y, int width, int height, int rotation) {
        return new ArrayList<Tracker.Det>();
    }
}
