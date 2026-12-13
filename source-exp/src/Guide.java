package com.instinct.videorecorder;

/**
 * Turns a face box into one short spoken line.
 *
 * Three things matter here. The words are the same ones he already knows from the earlier
 * builds ("Move back.", "Face in frame, centred."). The steps are small, so a slight drift
 * is spoken instead of being swallowed by a wide dead zone. And the light warning is part
 * of the same sentence, so he never loses the framing advice when the room is dim.
 */
public final class Guide {
    /**
     * Half width of the "good enough" window across the frame.
     *
     * He steers into this window by ear alone, with the tone as the only cue, so it has to be a
     * window a person can actually find and stay in. At 0.045 he was 14 per cent off centre and
     * heard nothing at all, which tells him nothing about which way to move. At 0.10 the window
     * is 20 per cent of the frame width, 128 pixels across on a 640 wide image, 64 pixels either
     * side of the middle. A face held anywhere in that band still looks centred in a portrait,
     * and it is wide enough to sweep into and hold without seeing it.
     */
    public static final double DEAD_X = 0.035;
    /** Where the face centre should sit down the frame. */
    public static final double TARGET_Y = 0.45;
    public static final double DEAD_Y = 0.02;
    /** Beyond this the drift counts as large, not slight. */
    private static final double STRONG_X = 0.14;
    private static final double STRONG_Y = 0.14;
    /** Face width: too far, good, too near. */
    private static final double NEAR_W = 0.60;
    private static final double A_BIT_NEAR_W = 0.53;
    private static final double A_BIT_FAR_W = 0.17;
    private static final double FAR_W = 0.13;
    private static final double EDGE = 0.05;
    private static final String DARK_TAIL = " The light on your face is low. Move somewhere brighter.";

    private Guide() {
    }

    /** Where the tone lets go: the margin he may still hear "centred" in. */
    public static final double LEAVE_X = DEAD_X * 1.5d;
    public static final double LEAVE_Y = DEAD_Y * 1.5d;

    /**
     * The centred decision, with the two meanings kept apart on purpose.
     *
     * He ruled that centred has to mean centred: a blind person cannot check the photo
     * afterwards, so a generous band is not kindness, it is the failure he described. And he
     * ruled that the photo is the strictest case: the tone may stay lit a little longer than the
     * app is willing to shoot.
     *
     * So there are two answers here and they are never the same one by accident:
     *   tight()  - inside DEAD_X / DEAD_Y and clear of the edges. This is the only band a photo
     *              may be taken in, and it does not widen for any reason.
     *   step()   - tight, or still inside the 1.5x margin after having been tight. This is what
     *              keeps the tone from chattering. It can be true while tight() is false, and
     *              that is correct: the tone is allowed to lag, the shutter is not.
     */
    public static final class Centre {
        private boolean latched;
        private boolean tight;

        public boolean step(double x, double y, double w, double h, boolean hasBox) {
            if (!hasBox) {
                this.latched = false;
                this.tight = false;
                return false;
            }
            double dx = java.lang.Math.abs((x + (w / 2.0d)) - 0.5d);
            double dy = java.lang.Math.abs((y + (h / 2.0d)) - TARGET_Y);
            boolean edgeBad = x <= EDGE || y <= EDGE || (x + w) >= (1.0d - EDGE) || (y + h) >= (1.0d - EDGE);
            this.tight = !edgeBad && dx <= DEAD_X && dy <= DEAD_Y;
            double bandX = this.latched ? LEAVE_X : DEAD_X;
            double bandY = this.latched ? LEAVE_Y : DEAD_Y;
            this.latched = !edgeBad && dx <= bandX && dy <= bandY;
            return this.latched;
        }

        /** The band a photo may be taken in. Never wider than DEAD_X / DEAD_Y. */
        public boolean tight() {
            return this.tight;
        }

        public boolean latched() {
            return this.latched;
        }

        public void reset() {
            this.latched = false;
            this.tight = false;
        }
    }

    /**
     * @param x      box left, 0..1 in the upright frame
     * @param y      box top
     * @param w      box width
     * @param h      box height
     * @param mirror true when the front camera preview is mirrored, so "left" means his left
     * @param dark   true when the light on the face is low
     * @return {key, spoken text}; the key changes only when the advice changes
     */
    public static String[] analyse(double x, double y, double w, double h, boolean mirror, boolean dark) {
        if (w <= 0 || h <= 0) {
            return new String[]{"none", "No face in view. Point the camera at your face, and check that the light is on your face."};
        }
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = cx - 0.5;
        if (!mirror) {
            dx = -dx;
        }
        double dy = cy - TARGET_Y;

        String horiz = "";
        if (dx < -DEAD_X) {
            horiz = dx < -STRONG_X ? "left" : "slightly left";
        } else if (dx > DEAD_X) {
            horiz = dx > STRONG_X ? "right" : "slightly right";
        }

        String vert = "";
        if (dy < -DEAD_Y) {
            vert = dy < -STRONG_Y ? "down" : "slightly down";
        } else if (dy > DEAD_Y) {
            vert = dy > STRONG_Y ? "up" : "slightly up";
        }

        String size = "";
        if (w < FAR_W) {
            size = "much closer";
        } else if (w < A_BIT_FAR_W) {
            size = "a little closer";
        } else if (w > NEAR_W) {
            size = "back";
        } else if (w > A_BIT_NEAR_W) {
            size = "a little back";
        }

        String edge = "";
        if (x <= EDGE) {
            edge = "left";
        } else if (x + w >= 1.0 - EDGE) {
            edge = "right";
        } else if (y <= EDGE) {
            edge = "top";
        } else if (y + h >= 1.0 - EDGE) {
            edge = "bottom";
        }

        if (!size.isEmpty() && !horiz.isEmpty() && !vert.isEmpty()) {
            vert = "";
        }

        String key = "h=" + horiz + "|v=" + vert + "|s=" + size + "|e=" + edge + (dark ? "|dark" : "");

        StringBuilder text = new StringBuilder();
        if (!edge.isEmpty()) {
            text.append("Face cut off at the ").append(edge).append(" edge.");
        }
        boolean first = edge.isEmpty();
        if (!horiz.isEmpty() || !vert.isEmpty() || !size.isEmpty()) {
            text.append(first ? "" : " ");
            text.append(clause(horiz, vert, size, true));
            text.append(".");
        } else if (edge.isEmpty()) {
            text.append("Face in frame, centred.");
        }
        if (dark) {
            text.append(DARK_TAIL);
        }
        return new String[]{key, text.toString()};
    }

    /** The state key in words, so the report can be read instead of parsed. */
    public static String stateName(String key) {
        if (key == null || key.length() == 0) {
            return "unknown";
        }
        if (key.equals("none")) {
            return "no face in view";
        }
        if (key.equals("dark")) {
            return "too dark to see";
        }
        if (key.equals("starting")) {
            return "starting up";
        }
        StringBuilder sb = new StringBuilder();
        String[] parts = key.split("\\|");
        for (String part : parts) {
            if (part.equals("dark")) {
                sb.append("light low, ");
                continue;
            }
            int eq = part.indexOf('=');
            if (eq < 0) {
                continue;
            }
            String k = part.substring(0, eq);
            String v = part.substring(eq + 1);
            String label = k.equals("h") ? "across" : k.equals("v") ? "down" : k.equals("s") ? "size" : k.equals("e") ? "edge" : k;
            String word;
            if (v.length() > 0) {
                word = v;
            } else {
                word = k.equals("e") ? "none" : "centred";
            }
            sb.append(label).append(' ').append(word).append(", ");
        }
        if (sb.length() > 2) {
            sb.setLength(sb.length() - 2);
        }
        return sb.toString();
    }

    /** True when the advice is "you are centred" - used only for the chime and the report. */
    public static boolean centred(String key) {
        return key != null && key.startsWith("h=|v=|s=|e=");
    }

    /**
     * Centred in the frame, ignoring how big the face is.
     *
     * The centre tone answers one question: am I in the middle. Distance is separate advice and
     * is spoken on its own, so a face that is a little too close must not silence the tone -
     * that left him with no tone at all for a whole session at 42 cm. Position only: across,
     * down, and whether the face is running out of the frame at an edge.
     */
    public static boolean centredPosition(String key) {
        if (!hasBox(key)) {
            return false;
        }
        String horiz = tokenOf(key, "h=");
        String vert = tokenOf(key, "v=");
        String edge = tokenOf(key, "e=");
        return horiz.length() == 0 && vert.length() == 0 && edge.length() == 0;
    }

    /**
     * True only when the key was built from a real face box.
     *
     * "none", "dark" and "starting" carry no position tokens at all, and an empty token reads
     * as centred: that is exactly how the tone came to sound on every frame with no face in
     * view. A box key always carries all four tokens in this order, so the shape of the key is
     * the test. Anything else is not a position, and a position that does not exist can never
     * be inside the window.
     */
    public static boolean hasBox(String key) {
        return key != null
                && key.startsWith("h=")
                && key.indexOf("|v=") > 0
                && key.indexOf("|s=") > 0
                && key.indexOf("|e=") > 0;
    }

    private static String tokenOf(String key, String name) {
        int at = key.indexOf(name);
        if (at < 0) {
            return "";
        }
        int from = at + name.length();
        int to = key.indexOf('|', from);
        return to < 0 ? key.substring(from) : key.substring(from, to);
    }

    private static String clause(String horiz, String vert, String size, boolean withVerb) {
        String a = join(horiz, vert);
        if (a.isEmpty()) {
            return size.isEmpty() ? "" : "Move " + size;
        }
        String out = "Move " + a;
        if (!size.isEmpty()) {
            out = out + " and " + size;
        }
        return out;
    }

    private static String join(String horiz, String vert) {
        if (horiz.isEmpty()) {
            return vert;
        }
        if (vert.isEmpty()) {
            return horiz;
        }
        return horiz + " and " + vert;
    }
}
