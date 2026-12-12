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
    private long lockAt;
    private boolean everLocked;
    private double lastCx;
    private double lastCy;

    public synchronized void reset() {
        have = false;
        vx = 0;
        vy = 0;
        everLocked = false;
    }

    public synchronized int switches() {
        return switches;
    }

    /** How long the face being followed now has been held, in milliseconds. */
    public synchronized long lockedForMs(long now) {
        if (!have || lockAt == 0) {
            return -1L;
        }
        return now - lockAt;
    }

    public synchronized boolean isLocked() {
        return have && android.os.SystemClock.uptimeMillis() - lastSeenAt < COAST_LIMIT_MS;
    }

    /**
     * How many detected faces are not the one being followed. A detection counts as his when
     * its centre falls inside the tracked box, so a slightly shifted detection of his own face
     * is never mistaken for a second person.
     */
    public static int others(List<Det> dets, double x, double y, double w, double h, double minWidth) {
        if (dets == null || w <= 0.0d || h <= 0.0d) {
            return 0;
        }
        int n = 0;
        for (int i = 0; i < dets.size(); i++) {
            Det d = dets.get(i);
            if (d == null || d.w < minWidth) {
                continue;
            }
            double cx = d.x + d.w / 2.0;
            double cy = d.y + d.h / 2.0;
            boolean mine = cx >= x && cx <= x + w && cy >= y && cy <= y + h;
            if (!mine) {
                n++;
            }
        }
        return n;
    }

    public synchronized State update(List<Det> dets, int frameW, int frameH, long now) {
        return update(dets, frameW, frameH, now, dets == null ? 0 : dets.size());
    }

    /**
     * @param faceCount how many faces are in this frame, so the tracker knows whether a face
     *                  that is not where the tracked one was could be somebody else. Once a
     *                  face is locked it is kept for the session and never handed over: with
     *                  several faces in frame the only face it will pick up is one sitting
     *                  where the tracked face was last seen.
     */
    public synchronized State update(List<Det> dets, int frameW, int frameH, long now, int faceCount) {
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
            Det pick = this.everLocked ? this.rePick(dets, faceCount) : pick(dets);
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
            if (!this.everLocked) {
                lockAt = now;
            }
            this.everLocked = true;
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
                double ncx;
                double ncy;
                double nvx;
                double nvy;
                if (jump < 0.006d) {
                    // smaller than the detector's own wobble: hold the box still instead of chasing it
                    ncx = cx;
                    ncy = cy;
                    nvx = vx * 0.5d;
                    nvy = vy * 0.5d;
                } else {
                    double alpha = jump > 0.09d ? 0.9d : jump > 0.04d ? 0.6d : 0.3d;
                    ncx = px + alpha * rx;
                    ncy = py + alpha * ry;
                    nvx = 0.5d * vx + 0.5d * ((ncx - cx) / dt);
                    nvy = 0.5d * vy + 0.5d * ((ncy - cy) / dt);
                }
                double nw = Math.abs(m.w - w) < 0.012d ? w : w + 0.35d * (m.w - w);
                double nh = Math.abs(m.h - h) < 0.012d ? h : h + 0.35d * (m.h - h);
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
                    Det pick = this.rePick(dets, faceCount);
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

    /**
     * The face to pick up again after losing the tracked one. With one face in the frame it is
     * that face; with several it must be the one sitting where the tracked face was last seen,
     * so another person can never take the lock.
     */
    private Det rePick(List<Det> dets, int faceCount) {
        if (dets == null || dets.isEmpty()) {
            return null;
        }
        if (faceCount <= 1) {
            return pick(dets);
        }
        for (int i = 0; i < dets.size(); i++) {
            Det d = dets.get(i);
            if (d == null) {
                continue;
            }
            double mx = d.x + d.w / 2.0;
            double my = d.y + d.h / 2.0;
            boolean whereItWas = mx >= cx - (w / 2.0) && mx <= cx + (w / 2.0) && my >= cy - (h / 2.0) && my <= cy + (h / 2.0);
            if (whereItWas) {
                return d;
            }
        }
        return null;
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

    /** The face closest to where the tracked face was last seen, so it re-locks on the same person. */
    private static Det nearest(List<Det> dets, double px, double py, double size) {
        if (dets == null || dets.isEmpty()) {
            return null;
        }
        Det best = null;
        double bestDist = 0.45d * Math.max(size, 0.1d);
        for (Det d : dets) {
            double dist = Math.hypot((d.x + d.w / 2.0d) - px, (d.y + d.h / 2.0d) - py);
            if (dist < bestDist) {
                bestDist = dist;
                best = d;
            }
        }
        return best != null ? best : pick(dets);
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
