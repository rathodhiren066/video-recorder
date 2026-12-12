package com.instinct.videorecorder;

/**
 * Decides whether a change of state is small enough to keep quiet.
 *
 * He cannot hold his head still the way a sighted person watching the preview can, so a stream
 * of small corrections is worse than no correction: it punishes him for something he cannot
 * control and it steps on the guidance that matters. A change that stays inside the middle band,
 * with no size advice, no edge, no head turn, no light problem, is not spoken. The tone and the
 * vibration still fire, so the feedback that is actually usable is untouched.
 */
public final class QuietDrift {
    private QuietDrift() {
    }

    /** True when the state is close enough to the middle that a change inside it needs no words. */
    public static boolean nearCentre(String key) {
        if (key == null || key.length() == 0) {
            return false;
        }
        if (key.equals("none") || key.equals("dark") || key.equals("starting")) {
            return false;
        }
        for (String part : key.split("\\|")) {
            int eq = part.indexOf('=');
            if (eq < 0) {
                return false;
            }
            String name = part.substring(0, eq);
            String value = part.substring(eq + 1);
            if (name.equals("h")) {
                if (value.equals("left") || value.equals("right")) {
                    return false;
                }
            } else if (name.equals("v")) {
                if (value.equals("up") || value.equals("down")) {
                    return false;
                }
            } else if (name.equals("s") || name.equals("e")) {
                if (value.length() > 0) {
                    return false;
                }
            } else {
                return false;
            }
        }
        return true;
    }
}
