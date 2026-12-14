package com.instinct.videorecorder;

/**
 * Runs the centre cue from the guidance's own centre state, and from nothing else.
 *
 * It used to hold the tone on for half a second after the guidance had already said he was out,
 * so he could hear the tone going while the guidance told him he was not centred. He called that
 * out: one definition of centred, or the two contradict each other. The tone now starts on the
 * frame the guidance says he is centred and stops on the very frame it says he is not, with no
 * grace period of its own. The cost is that the tone can cut a little sooner at the edge of the
 * band; he chose consistency over smoothness.
 */
public final class CentreCueGate {
    /** No hold at all: the tone follows the guidance exactly. */
    public static final long OUT_HOLD_MS = 0L;

    private boolean running;

    /**
     * @param centred what the guidance says on this frame
     * @param now     uptime in milliseconds, kept for the signature so a hold can be reintroduced
     * @return 1 when a cue should start, -1 when it should stop, 0 when nothing changes
     */
    public int step(boolean centred, long now) {
        if (centred) {
            if (!this.running) {
                this.running = true;
                return 1;
            }
            return 0;
        }
        if (this.running) {
            this.running = false;
            return -1;
        }
        return 0;
    }

    public boolean running() {
        return this.running;
    }

    /**
     * Forget that the tone is running, for when it is stopped by something other than the
     * guidance, such as the camera going quiet. The next frame that says centred starts it again.
     */
    public void reset() {
        this.running = false;
    }
}
