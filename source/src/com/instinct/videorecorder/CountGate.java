package com.instinct.videorecorder;

/**
 * Decides when the face count is worth saying out loud.
 *
 * The count flickers while somebody moves about in the background: two faces, one face, two
 * faces, a few frames apart. Saying every flicker made the app repeat "Two faces in the frame"
 * four times in ten seconds, on top of the guidance he is listening to. So a count is only a
 * real change once it has held still, and two real changes are never closer together than the
 * gap below.
 *
 * Rules:
 *  - a new count has to hold for STABLE_MS before it counts as a change at all, so a flicker
 *    never re-arms anything;
 *  - only two or more faces are spoken, because one face is the ordinary case and the guidance
 *    already covers it;
 *  - after a count has been spoken, nothing else is spoken for GAP_MS;
 *  - a count that has held still at one face is remembered silently, so the next real second
 *    face is a change again.
 */
public final class CountGate {
    /** How long a count must hold still before it is a real change. */
    static final long STABLE_MS = 2000L;
    /** How long after speaking a count before another count may be spoken. */
    static final long GAP_MS = 5000L;

    private int stable = -1;
    private long since;
    private int spoken = -1;
    private long spokeAt;

    /**
     * @param count faces in this frame
     * @param now   uptime in milliseconds
     * @return the number of faces to announce now, or 0 for silence
     */
    public int step(int count, long now) {
        if (count != this.stable) {
            this.stable = count;
            this.since = now;
            return 0;
        }
        if (now - this.since < STABLE_MS) {
            return 0;
        }
        if (count <= 1) {
            this.spoken = count;
            return 0;
        }
        if (count == this.spoken) {
            return 0;
        }
        if (this.spokeAt != 0L && now - this.spokeAt < GAP_MS) {
            return 0;
        }
        this.spoken = count;
        this.spokeAt = now;
        return count;
    }

    /** The count last spoken, or the count last settled at, for the report. */
    public int spoken() {
        return this.spoken;
    }

    /** When a count was last spoken, 0 when none has been. */
    public long spokeAt() {
        return this.spokeAt;
    }
}
