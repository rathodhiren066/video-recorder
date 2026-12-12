package com.instinct.videorecorder;

/**
 * Decides whether the matrix distance may be used, one decision for the whole session.
 *
 * Two distance scales mixed frame by frame would make "come closer" and "a little further back"
 * flap, and a saved spot measured on one scale cannot be compared with the other, so the app
 * picks one scale and keeps it. The matrix distance has to look sane against the eye-spacing
 * estimate most of the time before it is chosen; if it later looks wrong three times running,
 * the app drops back to the eye spacing and stays there.
 */
public final class DistanceCheck {
    private static final int WANT = 10;
    private static final int NEED = 7;

    private int seen;
    private int good;
    private int badRun;
    private boolean using;

    public synchronized boolean offer(boolean plausible) {
        seen++;
        if (plausible) {
            good++;
            badRun = 0;
        } else {
            badRun++;
        }
        if (!using && seen >= WANT && good >= NEED) {
            using = true;
        }
        if (using && badRun >= 3) {
            using = false;
            seen = 0;
            good = 0;
            badRun = 0;
        }
        return using;
    }

    public synchronized boolean using() {
        return using;
    }

    public synchronized int seen() {
        return seen;
    }

    public synchronized int good() {
        return good;
    }
}
