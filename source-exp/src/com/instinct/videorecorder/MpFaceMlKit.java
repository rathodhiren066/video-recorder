package com.instinct.videorecorder;

import android.graphics.Bitmap;
import android.graphics.Rect;

import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * Google ML Kit face detection, bundled so it needs no download and no Play Services.
 *
 * This is an experiment: the detector is created lazily and every call is guarded, so if ML Kit
 * cannot start on the phone the app keeps using the detector it had and says so in the report.
 * Nothing here may throw out into the framing loop.
 */
public final class MpFaceMlKit {
    private static final int WORK_WIDTH = 320;

    private FaceDetector detector;
    private Bitmap bitmap;
    private int[] argb;
    private int bw;
    private int bh;

    public volatile boolean ready;
    public volatile String status = "not started";
    public volatile long loadMs = -1;
    public volatile long lastMs = -1;
    public volatile int calls;
    public volatile int failures;

    public int[] lastGray;
    public int lastW;
    public int lastH;

    private MpFaceMlKit() {
    }

    public static MpFaceMlKit create(android.content.Context ctx) {
        MpFaceMlKit m = new MpFaceMlKit();
        long t0 = android.os.SystemClock.uptimeMillis();
        try {
            // Register ML Kit's own components by hand instead of through the manifest, so that
            // nothing of ML Kit runs at app startup. If it cannot start, the app keeps the
            // detector it already had and the report says why.
            java.util.List<com.google.firebase.components.ComponentRegistrar> registrars = new java.util.ArrayList<com.google.firebase.components.ComponentRegistrar>();
            registrars.add(new com.google.mlkit.common.internal.CommonComponentRegistrar());
            registrars.add(new com.google.mlkit.vision.face.internal.FaceRegistrar());
            com.google.mlkit.common.sdkinternal.MlKitContext.initializeIfNeeded(ctx, registrars);
            FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                    .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                    .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
                    .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                    .setMinFaceSize(0.08f)
                    .enableTracking()
                    .build();
            m.detector = FaceDetection.getClient(options);
            m.loadMs = android.os.SystemClock.uptimeMillis() - t0;
            m.ready = true;
            m.status = "ready";
        } catch (Throwable t) {
            m.ready = false;
            m.status = "could not start: " + t;
            android.util.Log.w("VideoRecorder", "ML Kit face detector could not start", t);
        }
        return m;
    }

    /** Same contract as the detector it replaces: normalised upright boxes, or null. */
    public List<Tracker.Det> detect(byte[] y, int width, int height, int rotation) {
        if (detector == null || !ready) {
            return null;
        }
        try {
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
            InputImage image = InputImage.fromBitmap(bitmap, 0);
            long t0 = android.os.SystemClock.uptimeMillis();
            List<Face> faces = Tasks.await(detector.process(image));
            lastMs = android.os.SystemClock.uptimeMillis() - t0;
            calls++;
            ArrayList<Tracker.Det> out = new ArrayList<Tracker.Det>(faces.size());
            for (Face f : faces) {
                Rect r = f.getBoundingBox();
                Tracker.Det d = new Tracker.Det();
                d.x = r.left / (double) gw;
                d.y = r.top / (double) gh;
                d.w = r.width() / (double) gw;
                d.h = r.height() / (double) gh;
                d.score = 0.9f;
                out.add(d);
            }
            return out;
        } catch (Throwable t) {
            failures++;
            status = "failed on a frame: " + t;
            android.util.Log.w("VideoRecorder", "ML Kit face detection failed", t);
            return null;
        }
    }

    /**
     * The same detector, handed a still bitmap instead of a camera frame.
     *
     * The saved photo is already upright, because the JPEG orientation is applied when it is
     * captured, so the image goes in with no rotation at all. This is the path that finds his face
     * in the photo when the live box was lost at the instant of the shot.
     */
    public List<Tracker.Det> detectBitmap(Bitmap bmp) {
        if (detector == null || !ready || bmp == null) {
            return null;
        }
        try {
            int gw = bmp.getWidth();
            int gh = bmp.getHeight();
            InputImage image = InputImage.fromBitmap(bmp, 0);
            long t0 = android.os.SystemClock.uptimeMillis();
            List<Face> faces = Tasks.await(detector.process(image));
            lastMs = android.os.SystemClock.uptimeMillis() - t0;
            calls++;
            ArrayList<Tracker.Det> out = new ArrayList<Tracker.Det>(faces.size());
            for (Face f : faces) {
                Rect r = f.getBoundingBox();
                Tracker.Det d = new Tracker.Det();
                d.x = r.left / (double) gw;
                d.y = r.top / (double) gh;
                d.w = r.width() / (double) gw;
                d.h = r.height() / (double) gh;
                d.score = 0.9f;
                out.add(d);
            }
            return out;
        } catch (Throwable t) {
            failures++;
            status = "failed on a still: " + t;
            android.util.Log.w("VideoRecorder", "ML Kit still detection failed", t);
            return null;
        }
    }
}
