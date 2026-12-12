package com.instinct.videorecorder;

import android.content.Context;
import android.graphics.Bitmap;

import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.components.containers.Category;
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.core.RunningMode;
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker;
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult;

import java.util.List;
import java.util.Optional;

/**
 * MediaPipe Face Landmarker: 478 points on the face, plus blendshapes and the head-pose
 * matrix. Bundled, offline, no Play services.
 *
 * The angles below are worked out from the landmarks themselves rather than from the
 * transformation matrix, because a landmark geometry can be checked off-device and a matrix
 * convention cannot. The matrix is still requested and reported so it can be cross-checked
 * on the phone.
 */
public final class MpFaceMesh {
    public static final String MODEL = "face_landmarker.task";

    /** Average adult distance between the outer corners of the eyes, in centimetres. */
    private static final double EYE_CORNER_CM = 9.0d;
    /** How much nose offset counts as a full turn. Tuned from the geometry of a 90 degree turn. */
    private static final double YAW_PER_RATIO = 90.0d;

    public static final class Mesh {
        public boolean found;
        public double yawDeg;        // positive: his head is turned to his own left
        public double pitchRatio;    // forehead-to-eye over eye-to-chin; grows as the chin drops
        public double rollDeg;       // positive: his head leans to the image right
        public double eyeDistance;   // normalised by frame width
        public double distanceCm;    // approximate, from the eye spacing and the lens
        public double smile;
        public double eyesOpen;
        public float[] matrix;
        /** What the landmark geometry said, kept so the matrix numbers can be checked against it. */
        public double yawLandmarkDeg;
        public double rollLandmarkDeg;
        public double distanceLandmarkCm;
    }

    private FaceLandmarker landmarker;
    private Bitmap bitmap;
    private int[] argb;
    private int bw;
    private int bh;

    public volatile boolean ready;
    public volatile String status = "starting";
    public volatile long loadMs = -1;
    public volatile long lastMs = -1;

    private MpFaceMesh() {
    }

    public static MpFaceMesh create(Context ctx) {
        MpFaceMesh m = new MpFaceMesh();
        long t0 = android.os.SystemClock.uptimeMillis();
        try {
            BaseOptions base = BaseOptions.builder().setModelAssetPath(MODEL).build();
            FaceLandmarker.FaceLandmarkerOptions options = FaceLandmarker.FaceLandmarkerOptions.builder()
                    .setBaseOptions(base)
                    .setRunningMode(RunningMode.IMAGE)
                    .setNumFaces(1)
                    .setMinFaceDetectionConfidence(0.4f)
                    .setMinFacePresenceConfidence(0.4f)
                    .setMinTrackingConfidence(0.4f)
                    .setOutputFaceBlendshapes(true)
                    .setOutputFacialTransformationMatrixes(true)
                    .build();
            m.landmarker = FaceLandmarker.createFromOptions(ctx, options);
            m.loadMs = android.os.SystemClock.uptimeMillis() - t0;
            m.ready = true;
            m.status = "ready";
        } catch (Throwable t) {
            m.ready = false;
            m.status = "failed: " + t;
            android.util.Log.w("VideoRecorder", "face landmarker could not start", t);
        }
        return m;
    }

    /**
     * The geometry, kept separate from the model so it can be tested without a phone.
     * All coordinates are normalised to the image (0..1).
     */
    public static Mesh geometry(double rightX, double rightY, double leftX, double leftY, double noseX, double noseY, double chinY, double foreheadY, int width, double focalMm, double sensorWidthMm) {
        Mesh mesh = new Mesh();
        double eyeMidX = (rightX + leftX) / 2.0d;
        double eyeMidY = (rightY + leftY) / 2.0d;
        double eyeDx = leftX - rightX;
        double eyeDy = leftY - rightY;
        double eyeDist = Math.hypot(eyeDx, eyeDy);
        if (eyeDist < 1.0e-4d) {
            return mesh;
        }
        mesh.found = true;
        mesh.eyeDistance = eyeDist;
        mesh.rollDeg = Math.toDegrees(Math.atan2(eyeDy, eyeDx));
        double noseOffset = (noseX - eyeMidX) / eyeDist;
        mesh.yawDeg = Math.max(-90.0d, Math.min(90.0d, noseOffset * YAW_PER_RATIO));
        double above = eyeMidY - foreheadY;
        double below = chinY - eyeMidY;
        mesh.pitchRatio = below > 1.0e-4d ? above / below : 0.0d;
        double iodPx = eyeDist * width;
        if (focalMm > 0.0d && sensorWidthMm > 0.0d && iodPx > 1.0d) {
            double focalPx = focalMm * width / sensorWidthMm;
            mesh.distanceCm = EYE_CORNER_CM * focalPx / iodPx;
        }
        return mesh;
    }

    /** Runs on an upright grey image. Returns null when the landmarker cannot run. */
    public Mesh detect(int[] gray, int width, int height, double focalMm, double sensorWidthMm) {
        if (landmarker == null || !ready || gray == null || width <= 0 || height <= 0) {
            return null;
        }
        if (bitmap == null || bw != width || bh != height) {
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            argb = new int[width * height];
            bw = width;
            bh = height;
        }
        int[] px = argb;
        for (int i = 0; i < px.length; i++) {
            int v = gray[i] & 255;
            px[i] = 0xff000000 | (v << 16) | (v << 8) | v;
        }
        bitmap.setPixels(px, 0, width, 0, 0, width, height);
        MPImage image = new BitmapImageBuilder(bitmap).build();
        long t0 = android.os.SystemClock.uptimeMillis();
        FaceLandmarkerResult result = landmarker.detect(image);
        lastMs = android.os.SystemClock.uptimeMillis() - t0;
        List<List<NormalizedLandmark>> faces = result.faceLandmarks();
        if (faces == null || faces.isEmpty()) {
            return new Mesh();
        }
        List<NormalizedLandmark> lm = faces.get(0);
        if (lm == null || lm.size() < 300) {
            return new Mesh();
        }
        Mesh mesh = geometry(lm.get(33).x(), lm.get(33).y(), lm.get(263).x(), lm.get(263).y(), lm.get(1).x(), lm.get(1).y(), lm.get(199).y(), lm.get(10).y(), width, focalMm, sensorWidthMm);
        if (!mesh.found) {
            return mesh;
        }

        Optional<List<List<Category>>> shapes = result.faceBlendshapes();
        if (shapes != null && shapes.isPresent() && !shapes.get().isEmpty()) {
            List<Category> cats = shapes.get().get(0);
            double blink = 0.0d;
            double smile = 0.0d;
            int blinks = 0;
            int smiles = 0;
            for (Category c : cats) {
                String name = c.categoryName();
                if (name == null) {
                    continue;
                }
                if (name.equals("eyeBlinkLeft") || name.equals("eyeBlinkRight")) {
                    blink += c.score();
                    blinks++;
                } else if (name.equals("mouthSmileLeft") || name.equals("mouthSmileRight")) {
                    smile += c.score();
                    smiles++;
                }
            }
            mesh.eyesOpen = blinks > 0 ? 1.0d - (blink / blinks) : 1.0d;
            mesh.smile = smiles > 0 ? smile / smiles : 0.0d;
        } else {
            mesh.eyesOpen = 1.0d;
        }

        Optional<List<float[]>> matrixes = result.facialTransformationMatrixes();
        if (matrixes != null && matrixes.isPresent() && !matrixes.get().isEmpty()) {
            mesh.matrix = matrixes.get().get(0);
        }
        return mesh;
    }
}
