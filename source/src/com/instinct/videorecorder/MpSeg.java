package com.instinct.videorecorder;

import android.content.Context;
import android.graphics.Bitmap;

import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.core.RunningMode;
import com.google.mediapipe.tasks.vision.imagesegmenter.ImageSegmenter;
import com.google.mediapipe.tasks.vision.imagesegmenter.ImageSegmenterResult;

import java.util.Optional;

/**
 * MediaPipe selfie segmentation: which pixels are the person and which are the room.
 *
 * The point is the light. A brightness number cannot tell a bright face in a dark room from
 * a dark face in front of a bright window, and the second one ruins a selfie. With the
 * person separated from the background the app can compare the two and say "the light is
 * behind you".
 */
public final class MpSeg {
    public static final String MODEL = "selfie_segmenter.tflite";

    public static final class Reading {
        public boolean ok;
        public double personFraction;
        public int personLuma;
        public int backgroundLuma;
        public boolean backlit;
        public String reason = "";
    }

    private ImageSegmenter segmenter;
    private Bitmap bitmap;
    private int[] argb;
    private int bw;
    private int bh;

    public volatile boolean ready;
    public volatile String status = "starting";
    public volatile long loadMs = -1;
    public volatile long lastMs = -1;

    private MpSeg() {
    }

    public static MpSeg create(Context ctx) {
        MpSeg m = new MpSeg();
        long t0 = android.os.SystemClock.uptimeMillis();
        try {
            BaseOptions base = BaseOptions.builder().setModelAssetPath(MODEL).build();
            ImageSegmenter.ImageSegmenterOptions options = ImageSegmenter.ImageSegmenterOptions.builder()
                    .setBaseOptions(base)
                    .setRunningMode(RunningMode.IMAGE)
                    .setOutputCategoryMask(true)
                    .setOutputConfidenceMasks(false)
                    .build();
            m.segmenter = ImageSegmenter.createFromOptions(ctx, options);
            m.loadMs = android.os.SystemClock.uptimeMillis() - t0;
            m.ready = true;
            m.status = "ready";
        } catch (Throwable t) {
            m.ready = false;
            m.status = "failed: " + t;
            android.util.Log.w("VideoRecorder", "selfie segmenter could not start", t);
        }
        return m;
    }

    /** Runs on an upright grey image; compares the person with the room behind him. */
    public Reading measure(int[] gray, int width, int height) {
        Reading reading = new Reading();
        if (segmenter == null || !ready || gray == null || width <= 0 || height <= 0) {
            reading.reason = "segmenter is not running";
            return reading;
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
        ImageSegmenterResult result;
        try {
            result = segmenter.segment(image);
        } catch (Throwable t) {
            lastMs = android.os.SystemClock.uptimeMillis() - t0;
            reading.reason = "the segmenter call failed: " + t;
            android.util.Log.w("VideoRecorder", "segmenter call failed", t);
            return reading;
        }
        lastMs = android.os.SystemClock.uptimeMillis() - t0;
        Optional<MPImage> maskImage = result.categoryMask();
        if (maskImage == null || !maskImage.isPresent()) {
            reading.reason = "the segmenter returned no mask";
            return reading;
        }
        MPImage mask = maskImage.get();
        int mw = mask.getWidth();
        int mh = mask.getHeight();
        if (mw <= 0 || mh <= 0) {
            reading.reason = "the mask came back empty";
            return reading;
        }
        // The mask is a byte buffer, not a Bitmap: BitmapExtractor cannot read it, so take the
        // bytes directly and copy them out before the image is closed.
        byte[] maskPixels = new byte[mw * mh];
        try {
            java.nio.ByteBuffer buffer = com.google.mediapipe.framework.image.ByteBufferExtractor.extract(mask);
            buffer.rewind();
            buffer.get(maskPixels, 0, Math.min(maskPixels.length, buffer.remaining()));
        } catch (Throwable t) {
            reading.reason = "the mask bytes could not be read: " + t;
            android.util.Log.w("VideoRecorder", "segmentation mask could not be read", t);
            try {
                mask.close();
            } catch (Throwable th) {
            }
            return reading;
        }
        try {
            mask.close();
        } catch (Throwable th) {
        }
        return fromMask(maskPixels, mw, mh, gray, width, height);
    }

    /**
     * Turns a category mask plus the grey frame into a reading. Kept separate from the
     * segmenter call so the maths can be checked off the phone with a made-up mask.
     */
    static Reading fromMask(byte[] maskPixels, int mw, int mh, int[] gray, int width, int height) {
        Reading out = new Reading();
        if (maskPixels == null || mw <= 0 || mh <= 0 || gray == null || width <= 0 || height <= 0) {
            out.reason = "nothing to read";
            return out;
        }
        long personSum = 0;
        long backgroundSum = 0;
        int personCount = 0;
        int backgroundCount = 0;
        for (int y = 0; y < mh; y++) {
            int gy = y * height / mh;
            if (gy >= height) {
                gy = height - 1;
            }
            for (int x = 0; x < mw; x++) {
                int gx = x * width / mw;
                if (gx >= width) {
                    gx = width - 1;
                }
                int luma = gray[(gy * width) + gx] & 255;
                int category = maskPixels[(y * mw) + x] & 255;
                if (category != 0) {
                    personSum += luma;
                    personCount++;
                } else {
                    backgroundSum += luma;
                    backgroundCount++;
                }
            }
        }
        int total = personCount + backgroundCount;
        if (total <= 0) {
            out.reason = "the mask had no pixels";
            return out;
        }
        if (personCount <= 0) {
            out.reason = "no person found in the frame";
            return out;
        }
        if (backgroundCount <= 0) {
            out.reason = "nothing but the person in the frame";
            return out;
        }
        out.ok = true;
        out.personFraction = personCount / (double) total;
        out.personLuma = (int) (personSum / personCount);
        out.backgroundLuma = (int) (backgroundSum / backgroundCount);
        out.backlit = out.backgroundLuma > 80 && (out.backgroundLuma - out.personLuma) > 25;
        return out;
    }
}
