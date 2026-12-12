package com.instinct.videorecorder;

/**
 * The words for the newer spoken lines: how far he is, and the one-sentence summary said
 * once the frame settles.
 *
 * Kept out of Guide on purpose. Guide holds the approved guidance wording and thresholds and
 * must not change, so everything added later lives here and is only ever spoken on top of the
 * approved line, after he is already centred.
 */
public final class Talk {

    private Talk() {
    }

    /** Distance in plain words, not a number read aloud. */
    public static String distanceWords(double cm) {
        if (cm < 22.0d) {
            return "very close, about a quarter of a metre away";
        }
        if (cm < 40.0d) {
            return "about a third of a metre away";
        }
        if (cm < 62.0d) {
            return "about half a metre away";
        }
        if (cm < 85.0d) {
            return "about three quarters of a metre away";
        }
        if (cm < 115.0d) {
            return "about a metre away";
        }
        return "more than a metre away";
    }

    /**
     * 0 good, 1 too far, 2 too close. The bands overlap so a face sitting on a boundary does
     * not make the app talk every frame.
     */
    public static int nextDistState(int state, double cm) {
        if (cm <= 0.0d) {
            return 0;
        }
        if (state == 0) {
            if (cm > 75.0d) {
                return 1;
            }
            if (cm < 35.0d) {
                return 2;
            }
            return 0;
        }
        if (state == 1) {
            return cm < 68.0d ? 0 : 1;
        }
        return cm > 42.0d ? 0 : 2;
    }

    /** What to say about the distance right now, or "" when it is fine. */
    public static String distanceLine(int state) {
        if (state == 1) {
            return " Come a little closer.";
        }
        if (state == 2) {
            return " A little further back.";
        }
        return "";
    }

    /**
     * One sentence: where he stands. Said once the frame settles, so it never competes with
     * the guidance that tells him what to do.
     */
    public static String summarySentence(boolean haveFace, double distCm, boolean lightMeasured, boolean backlit, boolean dark, int yawState, int pitchState, int rollState) {
        StringBuilder sb = new StringBuilder("Centred");
        if (haveFace && distCm > 0.0d) {
            sb.append(", ").append(distanceWords(distCm));
        }
        if (lightMeasured) {
            sb.append(backlit ? ", but the light is behind you" : ", light is good");
        } else if (dark) {
            sb.append(", and it is a little dark");
        } else {
            sb.append(", light not measured yet");
        }
        if (yawState != 0) {
            sb.append(", head turned");
        } else if (pitchState != 0) {
            sb.append(", chin not level");
        } else if (rollState != 0) {
            sb.append(", head tilted");
        } else {
            sb.append(", head straight");
        }
        sb.append(".");
        return sb.toString();
    }
}
