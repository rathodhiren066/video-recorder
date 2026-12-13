package com.instinct.videorecorder;

import android.content.Context;

/**
 * The MediaPipe face landmarker, left out of this build to keep the file small.
 *
 * It never reported a face on his phone (zero frames for a whole session in his own report), so
 * the head-turn, chin and distance readings it fed were already absent for him. The class keeps
 * the same shape and always says "no face", which is what it said in practice.
 */
public final class MpFaceMesh {

    public static final String MODEL = "face_landmarker.task";

    public static final class Mesh {
        public boolean found;
        public double yawDeg;
        public double pitchRatio;
        public double rollDeg;
        public double eyeDistance;
        public double distanceCm;
        public double smile;
        public double eyesOpen;
        public float[] matrix;

        public double yawLandmarkDeg;
        public double rollLandmarkDeg;
        public double distanceLandmarkCm;
    }

    public volatile boolean ready;
    public volatile String status = "not in this build, left out to keep the file small";
    public volatile long loadMs = -1L;
    public volatile long lastMs = -1L;

    public static MpFaceMesh create(Context ctx) {
        return new MpFaceMesh();
    }

    /** The landmark geometry, kept so the rest of the app compiles unchanged. */
    public static Mesh geometry(double rightX, double rightY, double leftX, double leftY, double noseX, double noseY, double chinY, double foreheadY, int width, double focalMm, double sensorWidthMm) {
        return new Mesh();
    }

    public Mesh detect(int[] gray, int width, int height, double focalMm, double sensorWidthMm) {
        return new Mesh();
    }
}
