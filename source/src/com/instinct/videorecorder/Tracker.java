package com.instinct.videorecorder;

import java.util.List;

/**
 * Locks onto one face and follows it.
 *
 * The detector only says "here are some faces this frame". This class decides which one
 * is *his* face: it predicts where the tracked face should be, matches the detection that
 * overlaps that prediction, and ignores every other face. Position and size are smoothed
 * so the guidance does not jitter, but the smoothing gives up quickly when the face really
 * moves so the words stay immediate.
 */
public final class Tracker {
    /** A detected face, normalised to the analysis image (0..1). */
    public static final class Det {
        public double x;
        public double y;
        public double w;
        public double h;
        public float score;
    }

    /** What the guidance should use for this frame. */
    public static final class State {
        public double x;
        public double y;
        public double w;
        public double h;
        public boolean locked;
        public boolean coasting;
        public double movedPx;
        public double speedPxS;
        public long missingMs;
    }

    private static final long COAST_LIMIT_MS = 900;

    private boolean have;
    private double cx;
    private double cy;
    private double w;
    private double h;
    private double vx;
    private double vy;
    private long lastAt;
    private long lastSeenAt;
    private int switches;
    private double lastCx;
    private double lastCy;

    public synchronized void reset() {
        have = false;
        vx = 0;
        vy = 0;
    }

    public synchronized int switches() {
        return switches;
    }

    public synchronized boolean isLocked() {
        return have && android.os.SystemClock.uptimeMillis() - lastSeenAt < COAST_LIMIT_MS;
    }

    public synchronized State update(List<Det> dets, int frameW, int frameH, long now) {
        State st = new State();
        double dt = lastAt == 0 ? 0.12 : (now - lastAt) / 1000.0;
        if (dt < 0.02) {
            dt = 0.02;
        }
        if (dt > 0.6) {
            dt = 0.6;
        }
        lastAt = now;
        double fw = frameW > 0 ? frameW : 1;

        if (!have) {
            Det pick = pick(dets);
            if (pick == null) {
                st.missingMs = now - lastSeenAt;
                return st;
            }
            cx = pick.x + pick.w / 2.0;
            cy = pick.y + pick.h / 2.0;
            w = pick.w;
            h = pick.h;
            vx = 0;
            vy = 0;
            have = true;
            lastSeenAt = now;
            lastCx = cx;
            lastCy = cy;
        } else {
            double px = cx + vx * dt;
            double py = cy + vy * dt;
            Det m = match(dets, px, py, w, h);
            if (m != null) {
                double mx = m.x + m.w / 2.0;
                double my = m.y + m.h / 2.0;
                double rx = mx - px;
                double ry = my - py;
                double jump = Math.hypot(rx, ry);
                double alpha = jump > 0.09 ? 0.9 : jump > 0.04 ? 0.65 : 0.45;
                double ncx = px + alpha * rx;
                double ncy = py + alpha * ry;
                double nw = w + 0.45 * (m.w - w);
                double nh = h + 0.45 * (m.h - h);
                double nvx = 0.5 * vx + 0.5 * ((ncx - cx) / dt);
                double nvy = 0.5 * vy + 0.5 * ((ncy - cy) / dt);
                double vmax = 2.0;
                if (nvx > vmax) {
                    nvx = vmax;
                }
                if (nvx < -vmax) {
                    nvx = -vmax;
                }
                if (nvy > vmax) {
                    nvy = vmax;
                }
                if (nvy < -vmax) {
                    nvy = -vmax;
                }
                cx = ncx;
                cy = ncy;
                w = nw;
                h = nh;
                vx = nvx;
                vy = nvy;
                lastSeenAt = now;
            } else {
                if (now - lastSeenAt > COAST_LIMIT_MS) {
                    Det pick = pick(dets);
                    if (pick == null) {
                        have = false;
                        st.missingMs = now - lastSeenAt;
                        return st;
                    }
                    cx = pick.x + pick.w / 2.0;
                    cy = pick.y + pick.h / 2.0;
                    w = pick.w;
                    h = pick.h;
                    vx = 0;
                    vy = 0;
                    switches++;
                    lastSeenAt = now;
                } else {
                    cx = px;
                    cy = py;
                }
            }
        }

        st.x = cx - w / 2.0;
        st.y = cy - h / 2.0;
        st.w = w;
        st.h = h;
        st.locked = now - lastSeenAt < COAST_LIMIT_MS;
        st.coasting = now - lastSeenAt > 90;
        st.movedPx = Math.hypot(cx - lastCx, cy - lastCy) * fw;
        st.speedPxS = st.movedPx / dt;
        st.missingMs = now - lastSeenAt;
        lastCx = cx;
        lastCy = cy;
        return st;
    }

    private static Det pick(List<Det> dets) {
        if (dets == null || dets.isEmpty()) {
            return null;
        }
        Det best = null;
        double bestScore = -1;
        for (Det d : dets) {
            double s = d.w * d.h * (0.5 + d.score);
            if (s > bestScore) {
                bestScore = s;
                best = d;
            }
        }
        return best;
    }

    private static Det match(List<Det> dets, double px, double py, double pw, double ph) {
        if (dets == null || dets.isEmpty()) {
            return null;
        }
        double pl = px - pw / 2.0;
        double pt = py - ph / 2.0;
        Det best = null;
        double bestIou = 0.1;
        for (Det d : dets) {
            double iou = iou(pl, pt, pw, ph, d.x, d.y, d.w, d.h);
            if (iou > bestIou) {
                bestIou = iou;
                best = d;
            }
        }
        if (best != null) {
            return best;
        }
        double gate = 0.45 * Math.max(pw, ph);
        double bestDist = gate;
        for (Det d : dets) {
            double dist = Math.hypot((d.x + d.w / 2.0) - px, (d.y + d.h / 2.0) - py);
            if (dist < bestDist) {
                bestDist = dist;
                best = d;
            }
        }
        return best;
    }

    private static double iou(double ax, double ay, double aw, double ah, double bx, double by, double bw, double bh) {
        double x1 = Math.max(ax, bx);
        double y1 = Math.max(ay, by);
        double x2 = Math.min(ax + aw, bx + bw);
        double y2 = Math.min(ay + ah, by + bh);
        double iw = x2 - x1;
        double ih = y2 - y1;
        if (iw <= 0 || ih <= 0) {
            return 0;
        }
        double inter = iw * ih;
        double union = aw * ah + bw * bh - inter;
        return union <= 0 ? 0 : inter / union;
    }
}
