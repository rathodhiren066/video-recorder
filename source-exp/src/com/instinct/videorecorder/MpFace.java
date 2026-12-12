package com.instinct.videorecorder;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.RectF;

import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.components.containers.Category;
import com.google.mediapipe.tasks.components.containers.Detection;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.core.RunningMode;
import com.google.mediapipe.tasks.vision.facedetector.FaceDetector;
import com.google.mediapipe.tasks.vision.facedetector.FaceDetectorResult;

import java.util.ArrayList;
import java.util.List;

/**
 * MediaPipe BlazeFace (short range) face detector, bundled in the app so it needs no
 * Google Play services and no network.
 *
 * The camera gives us the Y (brightness) plane of an NV21 frame. We rotate and shrink it
 * to a small upright grey image, hand that to MediaPipe, and get boxes back in normalised
 * upright coordinates (0..1), which is what the tracker and the guidance use.
 */
public final class MpFace {
    /**
     * Short range, which is the model this graph is configured for.
     *
     * The full range file (blaze_face_full_range.tflite, kept in assets) is not usable through
     * this API as it stands: it carries no MediaPipe metadata, so the detector graph keeps the
     * short range anchor count (896) while the model returns 2304 boxes, and every frame throws
     * RET_CHECK (raw_box_tensor->shape().dims[1])==(num_boxes_). On his phone that made the app
     * fall back to Haar at about 735 ms a frame. The long range job needs a model packaged with
     * its metadata, or an explicit anchor configuration, and that is a separate build.
     */
    public static final String MODEL = "blaze_face_short_range.tflite";
    public static final String FULL_RANGE_MODEL = "blaze_face_full_range.tflite";
    private static final int WORK_WIDTH = 320;

    private FaceDetector detector;
    private Bitmap bitmap;
    private int[] argb;
    private int bw;
    private int bh;

    public volatile boolean ready;
    public volatile String status = "starting";
    public volatile long loadMs = -1;
    public volatile long lastMs = -1;
    /** How many centre crop passes have run, and how many of them found a face. */
    public volatile int cropRuns;
    public volatile int cropHits;

    /** Brightness image from the last detection, upright, for light checks. */
    public int[] lastGray;
    public int lastW;
    public int lastH;

    private MpFace() {
    }

    public static MpFace create(Context ctx) {
        MpFace m = new MpFace();
        long t0 = android.os.SystemClock.uptimeMillis();
        try {
            BaseOptions base = BaseOptions.builder().setModelAssetPath(MODEL).build();
            FaceDetector.FaceDetectorOptions options = FaceDetector.FaceDetectorOptions.builder()
                    .setBaseOptions(base)
                    .setRunningMode(RunningMode.IMAGE)
                    .setMinDetectionConfidence(0.25f)
                    .setMinSuppressionThreshold(0.3f)
                    .build();
            m.detector = FaceDetector.createFromOptions(ctx, options);
            m.loadMs = android.os.SystemClock.uptimeMillis() - t0;
            m.ready = true;
            m.status = "ready";
        } catch (Throwable t) {
            m.ready = false;
            m.status = "failed: " + t;
            android.util.Log.w("VideoRecorder", "advanced detector could not start", t);
        }
        return m;
    }

    /**
     * Turns the frame into the small upright grey image without running the detector.
     *
     * Used on the frames where the face is already being followed, so the landmarker and the
     * light reading still get a fresh picture while the detector's 20 to 30 ms is not spent.
     */
    public boolean grab(byte[] y, int width, int height, int rotation) {
        if (!ready) {
            return false;
        }
        int[] dims = new int[2];
        int[] gray = FrameGray.nv21ToGrayWidth(y, width, height, rotation, WORK_WIDTH, dims);
        if (dims[0] <= 0 || dims[1] <= 0 || gray == null) {
            return false;
        }
        lastGray = gray;
        lastW = dims[0];
        lastH = dims[1];
        return true;
    }

    /** Returns detections as normalised upright boxes, or null when the detector cannot run. */
    public List<Tracker.Det> detect(byte[] y, int width, int height, int rotation) {
        if (detector == null || !ready) {
            return null;
        }
        int[] dims = new int[2];
        int[] gray = FrameGray.nv21ToGrayWidth(y, width, height, rotation, WORK_WIDTH, dims);
        int gw = dims[0];
        int gh = dims[1];
        if (gw <= 0 || gh <= 0) {
            return null;
        }
        lastGray = gray;
        lastW = gw;
        lastH = gh;
        return detectGray(gray, gw, gh);
    }

    /**
     * A second, magnified look at the middle of the frame, for a face that is too far away to fill
     * enough of the full frame for this model. The centre half of the frame is taken at twice the
     * usual resolution, so a small far face is twice as wide to the detector, and the boxes are
     * mapped back into full frame coordinates so everything downstream sees normal numbers.
     */
    public List<Tracker.Det> detectCentreCrop(byte[] y, int width, int height, int rotation) {
        if (detector == null || !ready) {
            return null;
        }
        int[] dims = new int[2];
        int[] big = FrameGray.nv21ToGrayWidth(y, width, height, rotation, WORK_WIDTH * 2, dims);
        int gw = dims[0];
        int gh = dims[1];
        if (gw < 8 || gh < 8) {
            return null;
        }
        int cw = gw / 2;
        int ch = gh / 2;
        int x0 = (gw - cw) / 2;
        int y0 = (gh - ch) / 2;
        int[] crop = new int[cw * ch];
        for (int r = 0; r < ch; r++) {
            java.lang.System.arraycopy(big, (y0 + r) * gw + x0, crop, r * cw, cw);
        }
        List<Tracker.Det> dets = detectGray(crop, cw, ch);
        if (dets == null) {
            return null;
        }
        for (Tracker.Det d : dets) {
            d.x = (x0 + (d.x * cw)) / gw;
            d.y = (y0 + (d.y * ch)) / gh;
            d.w = (d.w * cw) / gw;
            d.h = (d.h * ch) / gh;
        }
        return dets;
    }

    /** Runs the detector on a grey image and returns boxes normalised to that image. */
    private List<Tracker.Det> detectGray(int[] gray, int gw, int gh) {
        if (detector == null || !ready) {
            return null;
        }
        if (gw <= 0 || gh <= 0) {
            return null;
        }
        if (bitmap == null || bw != gw || bh != gh) {
            bitmap = Bitmap.createBitmap(gw, gh, Bitmap.Config.ARGB_8888);
            argb = new int[gw * gh];
            bw = gw;
            bh = gh;
        }
        int[] px = argb;
        for (int i = 0; i < px.length; i++) {
            int v = gray[i] & 255;
            px[i] = 0xff000000 | (v << 16) | (v << 8) | v;
        }
        bitmap.setPixels(px, 0, gw, 0, 0, gw, gh);
        MPImage image = new BitmapImageBuilder(bitmap).build();
        long t0 = android.os.SystemClock.uptimeMillis();
        FaceDetectorResult result = detector.detect(image);
        lastMs = android.os.SystemClock.uptimeMillis() - t0;
        List<Detection> found = result.detections();
        ArrayList<Tracker.Det> out = new ArrayList<Tracker.Det>(found.size());
        for (Detection d : found) {
            RectF r = d.boundingBox();
            Tracker.Det b = new Tracker.Det();
            b.x = r.left / (double) gw;
            b.y = r.top / (double) gh;
            b.w = r.width() / (double) gw;
            b.h = r.height() / (double) gh;
            List<Category> cats = d.categories();
            b.score = cats.isEmpty() ? 0f : cats.get(0).score();
            out.add(b);
        }
        return out;
    }
}
