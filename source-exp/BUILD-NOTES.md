# Video Recorder: how to build it from scratch

Everything here is what a fresh builder needs. Nothing important lives only on the machine that
built the last package.

## Two builds

- `source/` and `build.sh` at the repo root: the **master** build, the one served at
  `VideoRecorder.apk`. At the time of writing that is 5.5 (versionCode 47) and it must not be
  replaced without the user's word.
- `source-exp/`: the **experimental** build, ML Kit face detection plus every fix made after the
  master was frozen. Its manifest is `source-exp/AndroidManifest-exp.xml`, its script is
  `source-exp/build-exp.sh`. Publish it only under a version-specific filename.

Each build is published under its own immutable filename (`VideoRecorder-<version>.apk`) as well
as the moving link, so a build can never change under the user or the agent testing it.

## Toolchain

- JDK 17 (built with `/tmp/sdk/jdk-17.0.21.1+2`)
- Android build-tools 34 and `android.jar` for API 35 (`/tmp/sdk/android-14`, `/tmp/sdk/android-35`)
- `javac` must be run with `-encoding UTF-8`; the sources carry Hindi and Gujarati strings.
- Signing: `keystore.jks`, alias `vr`, store and key password `vrpass123`. The certificate
  SHA-256 is `b2f73366a04205920810ca4f346a009304996e1fae5c8617744f427b1db05a85`. Every build so
  far is signed with it, so it must be kept or upgrades will not install over each other.

## Master build

```
cd <repo>
bash build.sh          # javac, aapt2 link, d8, package, zipalign, apksigner
```
`build.sh` dexes whatever is in `build/classes`. **Always recompile into `build/classes` first**:
a stale classes directory once produced a package that carried the previous version's code.

## Experimental build (ML Kit)

`build-exp.sh` needs three things that are not in the repo, because they are 40 MB of third-party
binaries. `source-exp/tools/resolve.py` fetches them from Google Maven:

```
python3 source-exp/tools/resolve.py        # downloads the AAR/JAR chain into /tmp/mlk/dl
```

then extract what the build needs (classes, native libraries, models):

- every AAR's `classes.jar` -> `/tmp/mlk/jars/`, one per artifact, newest version per artifact id
- `jni/arm64-v8a/*.so` and `jni/armeabi-v7a/*.so` -> `/tmp/mlk/jni/<abi>/`
- `assets/` from `com.google.mlkit:face-detection` -> `/tmp/mlk/assets/models_bundled/`
- `source-exp/tools/filter_jars.py` writes `/tmp/mlk/jars-filtered.txt`, dropping ML Kit jars
  whose classes the app's own `libs/` already provide (firebase-encoders, transport, javax.inject,
  listenablefuture). Without that filter d8 fails with duplicate classes.

`build-exp.sh` also needs, from the existing master setup: `libs/*.jar` (MediaPipe tasks-vision,
guava, protobuf and friends), `/tmp/aar/jni/*/libmediapipe_tasks_vision_jni.so`, `build/res.zip`
(the app's resources, produced once by aapt2 from `res/`) and `assets/` (the landmarker and
BlazeFace models).

ML Kit is initialised **by hand**, not through the manifest:
`MlKitContext.initializeIfNeeded(ctx, registrars)` with `CommonComponentRegistrar` and
`FaceRegistrar`, inside a try/catch in `MpFaceMlKit.create`. That keeps anything of ML Kit from
running at app start, so a failure cannot crash the app; every frame then falls back to the
MediaPipe detector. Do not move this to a manifest provider.

## Publishing

GitHub Pages on `rathodhiren066/video-recorder`, `main` branch, root.

1. Add a deploy key at `https://github.com/rathodhiren066/video-recorder/settings/keys/new`
   (title `instinct-v2-deploy`, paste the public key, tick *Allow write access*).
2. `GIT_SSH_COMMAND="ssh -i <private key>" git push git@github.com:rathodhiren066/video-recorder.git HEAD:main`
3. Pages takes 30 to 60 seconds. Poll the exact URL and compare the sha256 with the built file.
   A 404 page is 9379 bytes; that is not the APK.
4. Delete the deploy key again.
5. Verify by downloading the live file: `aapt2 dump badging` for versionCode, `apksigner verify
   --print-certs` for the signature.

GitHub asks for sudo re-authentication for key changes after a few hours of inactivity; the
session can be confirmed with an emailed code.

## Open work at handover (13 Dec, ~12:10 IST)

1. **Vertical tolerance bug, unexplained.** A report showed "inside tolerance yes" with a down
   offset of 43 per cent against a 5 per cent vertical tolerance, and the tone sounded 17 times.
   The shipped rule (`Guide.centredPosition`) rejects both a vertical offset and an edge, and
   passes off-phone tests, so either the printed verdict is stale or the key the tone saw was
   different from the box in the report. First step: print the raw guidance key and the box on
   the Centre line so the next report shows what the tone actually decided on.
2. **Allocation load.** One session allocated 2.9 GB and ran 113 collections. The biggest
   allocator is `handleFrame` cloning the full brightness plane, about 2 MB a frame. The designed
   fix is a double buffer so the frame is never copied; it does not touch the recorder.
3. Anything that changes guidance timing (landmarker cadence, thresholds) needs the user's word
   first. His approved rules: the tone follows position only, wording and thresholds are his,
   the light warning must fire in a dark room, and the recording path must not be touched while
   he is testing it.
