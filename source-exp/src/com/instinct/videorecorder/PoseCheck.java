package com.instinct.videorecorder;

/**
 * Decides whether the matrix angles may be used, by checking them against the landmark angles
 * the app already trusts.
 *
 * A wrong sign here would tell him to turn the wrong way, so the matrix is never trusted on its
 * own word: it has to agree with the landmark geometry on the sign and stay close to it in size,
 * several times over, before it is used at all. If it then contradicts the landmarks twice, the
 * app goes straight back to the landmark angles and stays there.
 */
public final class PoseCheck {
    private static final int WANT = 4;
    private static final double CONFIDENT_YAW = 8.0d;
    private static final double CONFIDENT_ROLL = 6.0d;
    private static final double CLOSE = 25.0d;

    private int agree;
    private int disagree;
    private boolean using;

    public synchronized boolean offer(double matrixYaw, double landmarkYaw, double matrixRoll, double landmarkRoll) {
        boolean confidentYaw = Math.abs(landmarkYaw) >= CONFIDENT_YAW;
        boolean confidentRoll = Math.abs(landmarkRoll) >= CONFIDENT_ROLL;
        if (!confidentYaw && !confidentRoll) {
            return using;
        }
        boolean yawOk = !confidentYaw || (matrixYaw * landmarkYaw > 0.0d && Math.abs(matrixYaw - landmarkYaw) <= CLOSE);
        boolean rollOk = !confidentRoll || (matrixRoll * landmarkRoll > 0.0d && Math.abs(matrixRoll - landmarkRoll) <= CLOSE);
        if (yawOk && rollOk) {
            agree++;
            disagree = 0;
        } else {
            disagree++;
            agree = 0;
        }
        if (!using && agree >= WANT) {
            using = true;
        }
        if (using && disagree >= 2) {
            using = false;
            agree = 0;
        }
        return using;
    }

    public synchronized boolean using() {
        return using;
    }
}
