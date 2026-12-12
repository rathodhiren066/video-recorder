package com.instinct.videorecorder;

import android.content.Context;
import android.graphics.Bitmap;

import com.google.mediapipe.framework.image.BitmapExtractor;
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
        ImageSegmenterResult result = segmenter.segment(image);
        lastMs = android.os.SystemClock.uptimeMillis() - t0;
        Optional<MPImage> maskImage = result.categoryMask();
        if (maskImage == null || !maskImage.isPresent()) {
            return reading;
        }
        Bitmap mask;
        try {
            mask = BitmapExtractor.extract(maskImage.get());
        } catch (Throwable t) {
            android.util.Log.w("VideoRecorder", "segmentation mask could not be read", t);
            return reading;
        }
        if (mask == null) {
            return reading;
        }
        int mw = mask.getWidth();
        int mh = mask.getHeight();
        if (mw <= 0 || mh <= 0) {
            return reading;
        }
        int[] maskPixels = new int[mw * mh];
        mask.getPixels(maskPixels, 0, mw, 0, 0, mw, mh);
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
                int luma = gray[gy * width + gx] & 255;
                int category = maskPixels[y * mw + x] & 255;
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
        if (total <= 0 || personCount <= 0 || backgroundCount <= 0) {
            return reading;
        }
        reading.ok = true;
        reading.personFraction = personCount / (double) total;
        reading.personLuma = (int) (personSum / personCount);
        reading.backgroundLuma = (int) (backgroundSum / backgroundCount);
        reading.backlit = reading.backgroundLuma > 80 && (reading.backgroundLuma - reading.personLuma) > 25;
        return reading;
    }
}
