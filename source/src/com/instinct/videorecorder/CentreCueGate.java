package com.instinct.videorecorder;

/**
 * Decides when the centre cue starts and stops.
 *
 * The raw centre state flickers: sitting at the edge of the tolerance band, the face is inside
 * on one frame and outside on the next. Driving the tone from that made it stop and start
 * several times a second, which is the opposite of a steady tone to frame yourself by. His own
 * report showed the tone played twenty times for nine real entries.
 *
 * So the cue has its own hysteresis. Once it is running it keeps running until the face has been
 * out of the centre for OUT_HOLD_MS, and once it has stopped it only starts again on a frame
 * where the face is inside. A wobble shorter than OUT_HOLD_MS does neither.
 */
public final class CentreCueGate {
    /** How long the face must stay out of the centre before the cue ends. */
    public static final long OUT_HOLD_MS = 500L;

    private boolean running;
    private long outSince;

    /**
     * @param centred whether the face is inside the centre zone on this frame
     * @param now     uptime in milliseconds
     * @return 1 when a cue should start, -1 when it should stop, 0 when nothing changes
     */
    public int step(boolean centred, long now) {
        if (centred) {
            this.outSince = 0L;
            if (!this.running) {
                this.running = true;
                return 1;
            }
            return 0;
        }
        if (this.outSince == 0L) {
            this.outSince = now;
            return 0;
        }
        if (this.running && now - this.outSince >= OUT_HOLD_MS) {
            this.running = false;
            return -1;
        }
        return 0;
    }

    public boolean running() {
        return this.running;
    }
}
