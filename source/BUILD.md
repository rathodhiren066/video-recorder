# Video Recorder - source and build notes (v2.0)

Source for the signed APK served at
https://rathodhiren066.github.io/video-recorder/VideoRecorder.apk

The built APK lives at `VideoRecorder.apk` in the repo root. This `source/` folder is the
app itself so the code is never lost again.

## What is in the app

- `src/com/instinct/videorecorder/MainActivity.java` - screen, Camera2 preview + recording,
  the analysis loop, the spoken guidance and the diagnostic report.
- `src/com/instinct/videorecorder/MpFace.java` - MediaPipe BlazeFace face detector
  (bundled, no Play services, no network).
- `src/com/instinct/videorecorder/Tracker.java` - locks onto one face and follows it.
- `src/com/instinct/videorecorder/Guide.java` - turns the tracked box into one short spoken line.
- `src/com/instinct/videorecorder/HaarFace.java` + `FrameGray.java` - the old Haar cascade
  detector, kept as a fallback if MediaPipe cannot start.
- `assets/blaze_face_short_range.tflite` - the BlazeFace model.
- `assets/haarcascade_frontalface_default.xml` - the fallback cascade.

## Toolchain (not vendored here)

- JDK 17 (Adoptium)
- Android build-tools 34.0.0 (aapt2, d8, zipalign, apksigner)
- Android platform 35 (`android.jar`)

## Libraries (download from Google Maven / Maven Central)

    com.google.mediapipe:tasks-vision:0.10.14        (aar: classes.jar + jni/*/libmediapipe_tasks_vision_jni.so)
    com.google.mediapipe:tasks-core:0.10.14          (aar)
    com.google.protobuf:protobuf-javalite:4.26.1
    com.google.guava:guava:27.0.1-android
    com.google.flogger:flogger:0.6
    com.google.flogger:flogger-system-backend:0.6
    com.google.android.datatransport:transport-api:3.0.0
    com.google.android.datatransport:transport-runtime:3.1.0
    com.google.android.datatransport:transport-backend-cct:3.1.0
    com.google.firebase:firebase-encoders:17.0.0
    com.google.firebase:firebase-encoders-json:18.0.0
    com.google.firebase:firebase-encoders-proto:16.0.0
    com.google.guava:failureaccess:1.0.1
    com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava
    javax.inject:javax.inject:1
    org.checkerframework:checker-compat-qual:2.5.3

## Build

    BT=$ANDROID_HOME/build-tools/34.0.0
    AJ=$ANDROID_HOME/platforms/android-35/android.jar

    $BT/aapt2 compile --dir res -o build/res.zip
    $BT/aapt2 link -o build/base.apk -I $AJ --manifest AndroidManifest.xml \
        -R build/res.zip -A assets --min-sdk-version 24 --target-sdk-version 34 --auto-add-overlay

    javac -source 8 -target 8 -bootclasspath $AJ -classpath "libs/*" -d build/classes \
        $(find src -name '*.java')

    $BT/d8 --min-api 24 --lib $AJ --output dex $(find build/classes -name '*.class') <the jars above>

    # add classes.dex, assets and lib/<abi>/libmediapipe_tasks_vision_jni.so to base.apk
    $BT/zipalign -f -p 4 build/unsigned.apk build/aligned.apk
    $BT/apksigner sign --ks keystore.jks --ks-key-alias vr --out build/VideoRecorder.apk build/aligned.apk

## Signing key

From v2.0 on the app is signed with a **new** key: cert SHA-256
b2f73366a04205920810ca4f346a009304996e1fae5c8617744f427b1db05a85.
The v1.x key was lost with the build machine, so v2.0 will not install over v1.9 - uninstall
the old app first. Keep this keystore safe: every later version must use it, or the same
uninstall step is needed again.
