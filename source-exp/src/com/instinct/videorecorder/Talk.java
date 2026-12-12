package com.instinct.videorecorder;

/**
 * The words for the newer spoken lines: how far he is, and the one-sentence status.
 *
 * Kept out of Guide on purpose. Guide holds the approved guidance wording and thresholds and
 * must not change, so everything added later lives here and is only ever spoken on top of the
 * approved line.
 */
public final class Talk {

    private Talk() {
    }

    /** Distance in plain words, not a number read aloud. */
    public static String distanceWords(double cm) {
        if (Lang.current != Lang.EN) {
            return Lang.distanceWords(cm);
        }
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

    /** What to say about the distance as a correction, or "" when it is fine. */
    public static String distanceLine(int state) {
        if (Lang.current != Lang.EN) {
            return Lang.distanceLine(state);
        }
        if (state == 1) {
            return " Come a little closer.";
        }
        if (state == 2) {
            return " A little further back.";
        }
        return "";
    }

    /**
     * Whether a status sentence makes sense for this state. There is nothing to report about
     * where he stands when there is no face at all or it is too dark to see one: the guidance
     * line already says exactly that, and repeating it as a status would be nagging.
     */
    public static boolean summaryWanted(String key) {
        if (key == null || key.length() == 0) {
            return false;
        }
        return !key.equals("none") && !key.equals("dark") && !key.equals("starting");
    }

    /**
     * One sentence telling him where he stands right now, whatever the state: where the face
     * sits, how far away it is, what the light is doing and what his head is doing.
     */
    public static String summarySentence(String key, boolean haveFace, double distCm, int distState, boolean lightMeasured, boolean backlit, boolean dark, int yawState, int pitchState, int rollState) {
        if (Lang.current != Lang.EN) {
            return Lang.summarySentence(key, haveFace, distCm, distState, lightMeasured, backlit, dark, yawState, pitchState, rollState);
        }
        StringBuilder sb = new StringBuilder();
        String h = token(key, "h=");
        String v = token(key, "v=");
        String s = token(key, "s=");
        String e = token(key, "e=");
        if (e.length() > 0) {
            sb.append("Face cut off at the ").append(e).append(" edge");
        } else {
            String hw = horizontalWords(h);
            String vw = verticalWords(v);
            if (hw.length() == 0 && vw.length() == 0) {
                sb.append("Centred");
            } else {
                sb.append("Not centred, ");
                if (hw.length() > 0 && vw.length() > 0) {
                    sb.append(hw).append(" and ").append(vw);
                } else {
                    sb.append(hw.length() > 0 ? hw : vw);
                }
            }
        }
        String dist = "";
        if (haveFace && distCm > 0.0d) {
            if (distState == 1) {
                dist = "a bit far, " + distanceWords(distCm);
            } else if (distState == 2) {
                dist = "quite close, " + distanceWords(distCm);
            } else {
                dist = distanceWords(distCm);
            }
        } else if (s.length() > 0) {
            dist = s.indexOf("closer") >= 0 ? "too far away" : "too close";
        }
        if (dist.length() > 0) {
            sb.append(", ").append(dist);
        }
        // The dark warning is the same verdict the guidance and the report use, so it decides here
        // too. It used to be checked last, which let the summary say "light is good" while the
        // dark warning was on - the same contradiction he caught between the tone and the centre.
        if (dark) {
            sb.append(", a little dark");
            if (lightMeasured && backlit) {
                sb.append(", the light is behind you");
            }
        } else if (!lightMeasured) {
            sb.append(", light not measured yet");
        } else {
            sb.append(backlit ? ", the light is behind you" : ", light is good");
        }
        if (yawState == 1) {
            sb.append(", head turned to your left");
        } else if (yawState == 2) {
            sb.append(", head turned to your right");
        } else if (pitchState == 1) {
            sb.append(", chin down a little");
        } else if (pitchState == 2) {
            sb.append(", chin up a little");
        } else if (rollState != 0) {
            sb.append(", head tilted");
        } else {
            sb.append(", head straight");
        }
        sb.append(".");
        return sb.toString();
    }

    /** Where the face sits across the frame, in words. */
    private static String horizontalWords(String h) {
        if (h.equals("left")) {
            return "well over to the left";
        }
        if (h.equals("slightly left")) {
            return "a little left";
        }
        if (h.equals("right")) {
            return "well over to the right";
        }
        if (h.equals("slightly right")) {
            return "a little right";
        }
        return "";
    }

    /** Where the face sits up and down. The key holds the advice, so "up" means he is low. */
    private static String verticalWords(String v) {
        if (v.equals("up")) {
            return "sitting low";
        }
        if (v.equals("slightly up")) {
            return "a little low";
        }
        if (v.equals("down")) {
            return "sitting high";
        }
        if (v.equals("slightly down")) {
            return "a little high";
        }
        return "";
    }

    private static String token(String key, String name) {
        if (key == null) {
            return "";
        }
        String[] parts = key.split("\\|");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].startsWith(name)) {
                return parts[i].substring(name.length());
            }
        }
        return "";
    }

    /**
     * The state key in words for the report, describing what is actually true rather than what
     * he is being told to do. The key holds the advice, so "chin=up" means his chin is down.
     */
    public static String stateWords(String key) {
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
        String h = token(key, "h=");
        String v = token(key, "v=");
        String s = token(key, "s=");
        String e = token(key, "e=");
        String chin = token(key, "chin=");
        String yaw = token(key, "yaw=");
        String tilt = token(key, "tilt=");
        String dist = token(key, "dist=");
        String backlit = token(key, "backlit=");
        String hw = horizontalWords(h);
        String vw = verticalWords(v);
        if (hw.length() == 0 && vw.length() == 0) {
            sb.append("across and up and down centred");
        } else {
            if (hw.length() > 0) {
                sb.append(hw);
            }
            if (vw.length() > 0) {
                if (hw.length() > 0) {
                    sb.append(", ");
                }
                sb.append(vw);
            }
        }
        if (e.length() > 0) {
            sb.append(", cut off at the ").append(e).append(" edge");
        }
        if (s.indexOf("closer") >= 0) {
            sb.append(", face box too small");
        } else if (s.length() > 0) {
            sb.append(", face box too big");
        }
        if (dist.equals("far")) {
            sb.append(", too far away");
        } else if (dist.equals("near")) {
            sb.append(", too close");
        }
        if (chin.equals("up")) {
            sb.append(", chin down (told to raise it)");
        } else if (chin.equals("down")) {
            sb.append(", chin up (told to lower it)");
        }
        if (yaw.equals("left")) {
            sb.append(", head turned to your left");
        } else if (yaw.equals("right")) {
            sb.append(", head turned to your right");
        }
        if (tilt.equals("yes")) {
            sb.append(", head tilted");
        }
        if (backlit.equals("yes")) {
            sb.append(", light behind you");
        }
        if (key.indexOf("|dark") >= 0 || key.equals("dark")) {
            sb.append(", light low");
        }
        return sb.toString();
    }

    /** What the saved spot was, in words, said when he saves one. */
    public static String spotSavedWords(double cx, double cy, double distCm) {
        if (Lang.current != Lang.EN) {
            return Lang.spotSavedWords(cx, cy, distCm);
        }
        StringBuilder sb = new StringBuilder();
        double dx = cx - 0.5d;
        double dy = cy - 0.45d;
        if (dx < -0.045d) {
            sb.append("slightly left of centre");
        } else if (dx > 0.045d) {
            sb.append("slightly right of centre");
        } else {
            sb.append("across the middle");
        }
        if (dy < -0.05d) {
            sb.append(", a little high");
        } else if (dy > 0.05d) {
            sb.append(", a little low");
        }
        if (distCm > 0.0d) {
            sb.append(", ").append(distanceWords(distCm));
        }
        sb.append(".");
        return sb.toString();
    }

    /**
     * The way back to a saved spot, in the words he already knows from the guidance. Empty
     * when he is close enough to call it matched.
     */
    public static String spotLine(double dx, double dy, double sizeRatio, double distNow, double distSaved) {
        if (Lang.current != Lang.EN) {
            return Lang.spotLine(dx, dy, sizeRatio, distNow, distSaved);
        }
        String horiz = "";
        if (dx < -0.03d) {
            horiz = "left";
        } else if (dx > 0.03d) {
            horiz = "right";
        }
        String vert = "";
        if (dy > 0.04d) {
            vert = "up";
        } else if (dy < -0.04d) {
            vert = "down";
        }
        String far = "";
        if (distNow > 0.0d && distSaved > 0.0d) {
            if (distNow > distSaved + 8.0d) {
                far = "a little closer";
            } else if (distNow < distSaved - 8.0d) {
                far = "a little further back";
            }
        } else if (sizeRatio > 0.0d) {
            if (sizeRatio < 0.92d) {
                far = "a little closer";
            } else if (sizeRatio > 1.08d) {
                far = "a little further back";
            }
        }
        StringBuilder move = new StringBuilder();
        if (horiz.length() > 0) {
            move.append(horiz);
        }
        if (vert.length() > 0) {
            if (move.length() > 0) {
                move.append(" and ");
            }
            move.append(vert);
        }
        if (move.length() > 0) {
            if (far.length() > 0) {
                return "Move " + move + " and " + far + ".";
            }
            return "Move " + move + ".";
        }
        if (far.length() > 0) {
            return far.equals("a little closer") ? "Come a little closer." : "Move a little further back.";
        }
        return "";
    }

    /** How many faces are in the frame, in plain words. Nothing to say for one face. */
    public static String faceCountWords(int faces) {
        if (Lang.current != Lang.EN) {
            return Lang.faceCountWords(faces);
        }
        if (faces == 2) {
            return "Two faces in the frame.";
        }
        if (faces == 3) {
            return "Three faces in the frame.";
        }
        if (faces == 4) {
            return "Four faces in the frame.";
        }
        if (faces == 5) {
            return "Five faces in the frame.";
        }
        if (faces > 5) {
            return "More than five faces in the frame.";
        }
        return "";
    }

    /**
     * Chin state from the landmarker's forehead-to-eye over eye-to-chin ratio. The key holds
     * the advice, so 1 means the chin is dropped and 2 means it is raised. The neutral band is
     * wide on purpose: a relaxed face reads about 0.5 on this phone, and the old band
     * (below 0.6 counted as chin up) told him to lower his chin every time he was doing
     * nothing wrong.
     */
    public static int nextPitchState(int state, double ratio) {
        if (state == 0) {
            if (ratio > 1.20d) {
                return 1;
            }
            if (ratio < 0.42d) {
                return 2;
            }
            return 0;
        }
        if (state == 1) {
            return ratio < 1.05d ? 0 : 1;
        }
        return ratio > 0.46d ? 0 : 2;
    }

    /**
     * Said instead of the small corrections when nothing at all needs correcting: centred,
     * head level, distance in the good band and measured, light good, and exactly one face in
     * frame. Empty when anything is off.
     */
    public static String perfectLine(boolean centred, boolean noCorrections, int distState, double distCm, boolean lightOk, boolean backlit, boolean dark, int faces) {
        if (Lang.current != Lang.EN) {
            return perfectLineAllowed(centred, noCorrections, distState, distCm, lightOk, backlit, dark, faces) ? Lang.perfectLine() : "";
        }
        if (!centred || !noCorrections || distState != 0 || distCm <= 0.0d) {
            return "";
        }
        if (!lightOk || backlit || dark) {
            return "";
        }
        if (faces != 1) {
            return "";
        }
        return " Everything is right, hold steady.";
    }

    /**
     * Whether this state is asking him to change something. Used for the correction buzz, so it
     * must be true for any directional advice and for any extra line, and false when he is
     * centred with nothing to fix and false for "no face" and "too dark", which have no
     * direction to move in.
     */
    public static boolean needsCorrection(String key) {
        if (key == null || key.length() == 0) {
            return false;
        }
        if (key.equals("none") || key.equals("dark") || key.equals("starting")) {
            return false;
        }
        if (!Guide.centred(key)) {
            return true;
        }
        return key.contains("|yaw=") || key.contains("|chin=") || key.contains("|tilt=") || key.contains("|dist=") || key.contains("|backlit=") || key.contains("|dark");
    }

    private static boolean perfectLineAllowed(boolean centred, boolean noCorrections, int distState, double distCm, boolean lightOk, boolean backlit, boolean dark, int faces) {
        return centred && noCorrections && distState == 0 && distCm > 0.0d && lightOk && !backlit && !dark && faces == 1;
    }
}
