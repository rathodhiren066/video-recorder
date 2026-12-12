package com.instinct.videorecorder;

/**
 * Head pose and distance from the face landmarker's own transformation matrix.
 *
 * The landmarker fits a canonical 3D face to every frame and returns the matrix that carries
 * that model into camera space, in centimetres. That is a real 3D measurement, so it beats
 * working the angles out from where the nose sits between the eyes and guessing the distance
 * from how wide the eyes look.
 *
 * The matrix is column major, so element (row r, column c) is m[c * 4 + r]. The angles come out
 * as a standard ZYX decomposition, which reads zero for a face square to the camera. Whether
 * its signs match the convention the rest of the app already uses cannot be known off the phone,
 * so the caller checks it against the landmark geometry and only uses these numbers once they
 * have agreed - see PoseCheck.
 */
public final class MatrixPose {
    private MatrixPose() {
    }

    public static final class Pose {
        public boolean ok;
        public double yawDeg;
        public double pitchDeg;
        public double rollDeg;
        public double distanceCm;
    }

    public static Pose from(float[] m) {
        Pose p = new Pose();
        if (m == null || m.length < 16) {
            return p;
        }
        for (int i = 0; i < 16; i++) {
            if (Float.isNaN(m[i]) || Float.isInfinite(m[i])) {
                return p;
            }
        }
        double r00 = m[0];
        double r10 = m[1];
        double r20 = m[2];
        double r21 = m[6];
        double r22 = m[10];
        double sy = Math.hypot(r00, r10);
        p.pitchDeg = Math.toDegrees(Math.atan2(r21, r22));
        p.yawDeg = Math.toDegrees(Math.atan2(-r20, sy));
        p.rollDeg = Math.toDegrees(Math.atan2(r10, r00));
        double tx = m[12];
        double ty = m[13];
        double tz = m[14];
        p.distanceCm = Math.sqrt(tx * tx + ty * ty + tz * tz);
        p.ok = p.distanceCm > 5.0d && p.distanceCm < 400.0d;
        return p;
    }
}
