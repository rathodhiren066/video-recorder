package com.instinct.videorecorder;

/* loaded from: classes.dex */
public final class FaceGuide {
    public static final double BIG = 0.58d;
    public static final double EDGE = 0.02d;
    public static final double SMALL = 0.14d;
    public static final double TARGET_Y = 0.45d;
    public static final double TOLX = 0.1d;
    public static final double TOLY = 0.1d;

    private FaceGuide() {
    }

    public static java.lang.String[] analyse(double d, double d2, double d3, double d4, boolean z) {
        java.lang.String str;
        java.lang.String str2;
        java.lang.String str3;
        if (d3 <= 0.0d || d4 <= 0.0d) {
            return new java.lang.String[]{"none", "No face in view. Point the camera at your face."};
        }
        double d5 = d + (d3 / 2.0d);
        double d6 = d2 + (d4 / 2.0d);
        java.lang.String str4 = "left";
        if (d5 < 0.5d) {
            str = z ? "left" : "right";
        } else if (d5 <= 0.5d) {
            str = "";
        } else {
            str = z ? "right" : "left";
        }
        if (d6 < 0.45d) {
            str2 = "down";
        } else if (d6 <= 0.45d) {
            str2 = "";
        } else {
            str2 = "up";
        }
        if (!str.isEmpty() && !str2.isEmpty()) {
            str3 = "Move " + str + " and " + str2 + ".";
        } else if (!str.isEmpty()) {
            str3 = "Move " + str + ".";
        } else if (str2.isEmpty()) {
            str3 = "";
        } else {
            str3 = "Move " + str2 + ".";
        }
        if (d > 0.02d) {
            if (d + d3 >= 0.98d) {
                str4 = "right";
            } else if (d2 <= 0.02d) {
                str4 = "top";
            } else if (d2 + d4 < 0.98d) {
                str4 = "";
            } else {
                str4 = "bottom";
            }
        }
        if (!str4.isEmpty()) {
            return new java.lang.String[]{"edge:" + str4, "Face cut off at the " + str4 + " edge." + (str3.isEmpty() ? "" : " " + str3)};
        }
        if (d3 < 0.14d) {
            return new java.lang.String[]{"far", "Move closer."};
        }
        if (d3 > 0.58d) {
            return new java.lang.String[]{"near", "Move back."};
        }
        boolean z2 = java.lang.Math.abs(d5 - 0.5d) > 0.1d;
        boolean z3 = java.lang.Math.abs(d6 - 0.45d) > 0.1d;
        if (!z2 && !z3) {
            return new java.lang.String[]{"centred", "Face in frame, centred."};
        }
        java.lang.String[] strArr = new java.lang.String[2];
        strArr[0] = "move:" + str + ":" + str2;
        if (str3.isEmpty()) {
            str3 = "Face in frame, centred.";
        }
        strArr[1] = str3;
        return strArr;
    }
}
