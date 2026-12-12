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
    /** Half width of the "good enough" window across the frame. */
    private static final double DEAD_X = 0.045;
    /** Where the face centre should sit down the frame. */
    private static final double TARGET_Y = 0.45;
    private static final double DEAD_Y = 0.05;
    /** Beyond this the drift counts as large, not slight. */
    private static final double STRONG_X = 0.14;
    private static final double STRONG_Y = 0.14;
    /** Face width: too far, good, too near. */
    private static final double NEAR_W = 0.60;
    private static final double A_BIT_NEAR_W = 0.53;
    private static final double A_BIT_FAR_W = 0.17;
    private static final double FAR_W = 0.13;
    private static final double EDGE = 0.02;
    private static final String DARK_TAIL = " The light on your face is low. Move somewhere brighter.";

    private Guide() {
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
