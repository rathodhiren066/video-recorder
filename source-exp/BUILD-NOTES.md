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
- Signing: `keystore.jks`, alias `vr`. The certificate SHA-256 is
  `b2f73366a04205920810ca4f346a009304996e1fae5c8617744f427b1db05a85`. Every build so far is
  signed with it, so it must be kept or upgrades will not install over each other.
- **The keystore and its passphrase are not in this repo and must never be committed.** Keep the
  file outside the tree and supply the passphrase at build time through the `VR_KS_PASS`
  environment variable, or put it in a file outside the repo and set `VR_KS_PASS_FILE` to that
  path. `build-exp.sh` hands it to `apksigner` with `env:`, so it never appears on a command line
  either. Older revisions of this file and of `build-exp.sh` carried the passphrase in plain
  text; those are left alone rather than rewriting history, but nothing new may repeat it. The
  certificate fingerprint above is public on purpose: it is how a build is checked against the
  one the phone already trusts.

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

- **The ML Kit bundled models are part of the package.** Copy `/tmp/mlk/assets/models_bundled`
  into `assets-exp/` before the build. Without it the APK builds cleanly and is 3.5 MB small,
  and ML Kit has no model to run on. Diff the finished package against the previous one; a
  missing asset set is otherwise invisible.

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

## What changed on 13 Dec (6.1 and 6.2)

### 6.1-mlkit (versionCode 53): the centre tone sounded with no face in view

The guidance key for the no-face state is the single word `none`, and it carries no position
tokens at all. `Guide.centredPosition` asked whether the across, down and edge tokens were empty,
and on a key with no tokens every answer is yes, so an empty frame read as perfectly centred. One
cause, both symptoms: the tone on every empty frame, and a Centre line saying "inside tolerance
yes" next to a 43 per cent down offset that was simply printed from the last frame that still had
a face. The vertical term was never ignored.

The fix: `Guide.hasBox` accepts a key only when it has the four-token shape a real box produces,
`centredPosition` refuses everything else, and the tone additionally requires a live box on that
frame. The Centre line now prints the raw guidance key and the box the verdict was made on, with
its age, and says in words when there is no live box and the offsets below are older.

### 6.2-mlkit (versionCode 54): the per-frame frame copy

`handleFrame` cloned the whole NV21 frame on every analysed frame, about 1.4 MB at 720p and eleven
megabytes a second. That was most of the 2.9 GB a session allocated and the reason for 113
collections. `spareFrame` now takes turns between two buffers, safe because the loop never starts
a second analysis while one is running. The bytes the analysis sees are identical. This does not
touch guidance, the recorder, or any threshold.

### 6.3-mlkit (versionCode 55): the analysis cadence

He asked for the loop to keep running at the detector's own speed and accepted the heat and
battery cost. While a face is tracked, `handleFrame` now allows an analysis to start every 60 ms
instead of 120 ms, about fifteen a second against eight; with no track it falls back to the old
120 ms gap so an idle camera does not burn power. Each analysis averages 63 ms, so the loop now
runs at the detector's own speed rather than at our limiter. The report prints the gap in use.
Detection, guidance, the tone rule and the recorder are unchanged.

If the heat ever becomes the problem, the one-line lever is to add `|| this.recording` to that
condition so the fast cadence applies only while not recording. That was offered to the user and
deliberately not taken: he wants it running continuously, and it is his call, not a builder's.

## Open work at handover (13 Dec, ~12:20 IST)

1. **Landmarker and pose cadence.** Running the landmarker on one analysed frame in four instead
   of one in three would cut its share of the load, but it changes how often the head-turn, chin
   and tilt advice can change. That is the user's decision, not a builder's: ask before changing
   it. The double buffer in 6.2 and the faster loop in 6.3 needed no such permission and are in.
2. **`MpFaceMlKit.lastGray` is a fresh `int[]` every frame, and that is deliberate.** The light
   check reads that plane on its own thread while the next frames are analysed, so reusing it
   would hand the light check a plane that is being overwritten. If it is ever made reusable, the
   light check needs its own copy first.
3. Anything that changes guidance timing (cadence, thresholds, tolerance) needs the user's word
   first. His approved rules: the tone follows position only, wording and thresholds are his, the
   light warning must fire in a dark room, and the recording path must not be touched while he is
   testing it.
4. Both builds since 5.5 were made with a toolchain rebuilt from scratch on 13 Dec: JDK 17,
   build-tools 34, platform 35, and the sixteen libraries at the versions `source/BUILD.md` pins.
   Nothing in that rebuild is special-cased; the notes above are enough to do it again.

## 7.0-mlkit (versionCode 62) - photo mode

- One mode switch beside the camera switch: label names the mode it will enter, video is the
  default on every open. Photo mode hides start/pause/stop and shows Auto photo, Take a photo,
  Save photo to phone, Share photo, Delete the last photo.
- Still capture runs on its own JPEG ImageReader at the largest JPEG size the camera reports.
  The preview and the detector keep their small stream, so guidance and tones do not stop.
  If the phone refuses that stream combination the session ladder retries with a still size
  under 1920 px and the diagnostic report says which size was used.
- Auto: one photo each time the face arrives in the centre, taken from the same cue that starts
  the centred tone. Nothing while he stays centred, nothing while he is outside, one more when
  he comes back. A 1.2 s floor is the boundary guard. If he switches into photo mode while
  already centred, one photo is taken 0.9 s later.
- Photos stay in the app's own Pictures folder until he presses Save photo to phone. Nothing
  reaches the gallery by itself. Share photo hands the unsaved file to the share sheet through
  ShareProvider (token URIs, no path traversal). Share the last recording does the same for the
  finished video, so a share no longer needs a gallery copy first.
- No eye-state check anywhere, by his instruction: for many blind people the eyes do not open
  or blink in the ordinary way, so an eye-open gate would stop the photo being taken at all.
- Detector configuration unchanged from 6.9 (ML Kit FAST, no landmarks, no contours, no
  classification, min face size 0.08) so the cadence he has now is not put at risk unmeasured.

## 7.1-mlkit (versionCode 63) - centred has to mean centred, and a real shutter click

- He ruled that a blind person cannot check a photo afterwards, so a generous band is the failure,
  not kindness. The verdict is tight everywhere now, guidance included:
    DEAD_X 0.10 -> 0.035 (across, of frame width)
    DEAD_Y 0.05 -> 0.02 (down, of frame height, around the 0.45 line)
    EDGE   0.02 -> 0.05 (the box must stay this clear of every frame edge)
- Two meanings, kept apart in Guide.Centre on purpose:
    tight()  the band a photo may be taken in. Never widens, for anything.
    step()   the tone, which is tight on the way in and holds to 1.5x on the way out
             (LEAVE_X 0.0525, LEAVE_Y 0.03) so it cannot chatter.
  takePhoto(boolean mustBeTight) refuses every automatic shot outside tight(), so no later change
  can quietly let a shot out of the tone's margin. The button he presses is never refused.
- The tone and the speech share the same tightened tokens; video mode gets the same verdict
  because it is the same analysis path.
- Diagnostic report: the band constants, and the across/down offset of the last ten photos at the
  moment of capture, so what the app called centred can be proved instead of argued from a picture.
- Shutter: every capture plays a real click (assets/shutter.wav, 0.13 s, two transients, synthesised
  here rather than sampled from anywhere), through a SoundPool on the media stream at full level,
  fired at the instant the capture request is issued. Silent and vibrate mode do not mute media, so
  the click still sounds. A failed capture plays no click; he hears the spoken failure line instead.
- Still unchanged: detector configuration (ML Kit FAST, no landmarks/contours/classification), the
  guidance wording, the tones, the earphone rule, the close-all teardown and the recording path.

## 8.0-mlkit (versionCode 64) - the one batch

Fixes
- "What does the camera see?" now actually speaks. It used to be put on the shared speech queue,
  which every guidance line flushes and every centred-state change stops, so he never heard it.
  Now it stops the voice, speaks the verdict first, then three short lines, all in his language,
  and holds guidance speech (not the tones, shutter or vibration) for 22 seconds so nothing can
  cut it. The report logs the press, the line count, the characters and the utterance ids.
- "Save my good spot" and "Go back to my spot" are gone, with the saved-spot storage, the 30 second
  walk-back coaching and their report line. He was being asked to judge which framing was good.

Photo checks, after every still (spoken only when one fails; numbers always in the report)
- Almost black, or a covered lens, or too dark: mean luma and the dark-pixel share.
- Washed out: the share of blown pixels.
- Light above, on his forehead: top third against bottom third of the face box. Then side light.
- Head turned or tilted at the instant of the shot: the pose states sampled at capture.
- More than one face, and a face at the edge.
- Sharpness: measured and written to the report only. No spoken verdict until his own photos set
  the threshold.

Recording summary
- Frame by frame, how much of the take his face was actually in, and where it was not. Spoken after
  the take-length line: "You were in frame the whole time." or "You were out of frame for 4 seconds.
  Between 0:34 and 0:38."

Live guidance
- Phone tilt from the accelerometer: "The phone is tilted. Hold it level." once per episode, only
  while the camera is seeing him, 14 degrees in and 7 degrees out.
- Multi-face was already spoken; the count line and the post-shot check both use it.

Loud mode
- A setting that holds the phone's media volume at maximum while the app is open, so guidance and
  tones carry in a noisy room. The level he had is put back when he leaves the app or turns it off.

Naming
- "Name this photo" opens a name box; the name becomes the file name, so it travels into the gallery
  and into the share.

Not in this build: the earphone stereo pan of the tone. It touches the one thing he depends on most
to hear "centred", and it gets its own build rather than riding along with twelve other changes.

## 8.1-mlkit (versionCode 65) - the move tone pans to the ear he should move towards

- Earphones only. Without earphones nothing changed: the mono off-centre blip, the mono centred
  tone and the mono chime are the same tracks, the same buffers and the same calls as 8.0.
- With earphones, the off-centre blip plays on a stereo track. The pan comes from the same dx the
  guidance uses, sign and all, so the ear that hears the blip is the ear he should move towards,
  and it is fully panned at 0.14 of the frame width and proportional below that. At the centre the
  pan is 0, equal in both ears, and the off blip stops anyway because the steady centred tone takes
  over.
- Any failure in the stereo path sets stereoBroken and falls through to the mono blip in the same
  call, so a panning fault cannot take the tone away. The report prints whether stereo is on, the
  last pan value and the number of stereo failures.
- Guide.STRONG_X became public so the pan and the words cannot drift apart.

## 8.2-mlkit (versionCode 66) - one voice, named light, silence after the shot, faster

- Light direction is named on both axes, with the way to move: above (tilt the phone down or step
  back), below (raise the phone), from your left / from your right (turn a little that way), behind
  you (turn around so the light is in front). Two axes are said together. The saved photo is not
  mirrored, so a brighter right side of the face box is light on his left; that sign is commented in
  the code because it is the one that is easy to get backwards.
- One guidance voice: the app's own engine, always, whether or not TalkBack is on. The status line
  is marked not important for accessibility and no live region, so TalkBack never reads the same
  sentence. Accessibility announcements are now only the fallback while the engine is not ready.
  TalkBack still reads every button and control; that is how he navigates.
- Courtesy hold: while touch exploration is on and his fingers are on the screen, the app's own
  voice waits, then resumes. TalkBack is never fought with.
- Silence after the shot: a photo sets a quiet flag; all guidance speech is held until he next
  arrives in the centre. Tones, shutter and vibration keep working, because the tone is how he
  frames. A manual shot (button) also goes quiet; it clears on the next centred arrival.
- Faster: the state debounce went from 150 ms to 60 ms and the status sentence from 2 s to 500 ms
  after the last guidance change. Instant on a real change, still nothing repeated.

## 8.3-mlkit (versionCode 67) - the post-shot result stays on screen as readable text

- A focusable text block sits just above the buttons, directly after the status line in the reading
  order, so TalkBack reaches it right after the camera preview rather than at the bottom.
- It carries everything the app said at the click and where he was: "Photo result. Face 2.1% right
  of centre. Head 1.4% below the middle. Face distance 47 centimetres. Faces 1. <problem line or
  No problem found.>". Written to the view and to its content description.
- It never announces itself. No live region, no announcement call: the app's voice speaks once at
  the click, the text is silent until he goes to it, and he can read it as often as he likes.
- Double tapping it re-speaks the same line in the app's own voice.
- Before any photo it reads "Photo result. No photo yet."
- The report prints the same text under "Photo result on screen:".

## 8.4-mlkit (versionCode 68) - the way out of the silence

- New photo-mode button "Take another photo". Pressing it speaks "Guidance back on." and, a second
  later so the confirmation is not cut off, clears the post-shot quiet and forces the current
  verdict to be spoken again at once. From there the guidance runs exactly as it did before the
  first photo: same lines, same rules, same tones, same speed.
- Why it was needed: the silence after a shot cleared only on his next arrival in the centre, and
  getting back to the centre is precisely what the guidance is for. He was stranded until he
  happened to land centred.
- The photo result block, the single voice, the named light directions, the speed and the earphone
  pan are untouched.

## 8.5-mlkit (versionCode 69) - the summary gets its turn, words wait, report fits

- Summary priority: if the verdict has been stable two seconds and the summary has not been said for
  ten, it is spoken with flush and is allowed to interrupt a guidance line. It is never queued, so it
  can never be stale. The old "skip if busy" path is what starved it to 106 seconds of silence.
- Words wait a quarter second, the tone does not: a new spoken line must persist 250 ms before it
  starts, and no line starts at all when the face box is within 1 per cent of the centred boundary.
  The speech cut itself is unchanged. This is only about not starting a line that is about to die.
- Report fits the 4096-character message limit that truncated his last two reports at exactly 4096:
  an ANSWERS FIRST block at the top (photo mode and still size, pan, tilt and loud mode, centre now,
  voice and cut counts, report button, take frames, photo result, guidance voice, TalkBack and the
  centre band), then the usual detail. The shared report is cut at a line boundary at 4000 characters
  with a note, and "Send full diagnostic report" shares the uncapped one.
- Only the last three photo entries are printed in the report, to keep the answers inside the cap.

## 8.6-mlkit (versionCode 70) - the still's shape, the face-region dark check, and honest SCO

- Still size now prefers the largest JPEG whose shape matches the analysis stream within one per
  cent, so the face box maps onto the right pixels and he gets a 4:3 photo at full size instead of
  a 2.16:1 2.5 MP one. The JPEG sizes the camera offers are logged and printed in the report.
- Post-shot dark check judges the FACE REGION of the still at the same 80 and 95 lines the live
  dark warning uses, instead of a whole-frame average that a bright window lifts. His 53-reading
  photo now says "too dark" instead of "No problem found".
- SCO: the report no longer claims stereo on a mono link. It says the pan is not possible on this
  route, and he hears one line the first time, explaining why and that wired earphones give the side.
- Photo result text: no plus sign next to a direction word ("2.6% left of centre", not "+2.6%").
- The photo result block is photo mode only; in video mode it is not on screen at all.

## 8.7-mlkit (versionCode 71) - the pan is gone, the tone tells the state by pitch

- Removed entirely: the stereo track, the pan calculation, the equal-power gains, the stereo
  failure guard, the SCO explanation and the pan line in the report. It was never deliverable over
  his Bluetooth hands-free link and he does not want it.
- The tones now carry the state on their own, mono everywhere, on speaker and on any earphones:
  centred is the steady 660 Hz tone, unchanged; off centre is a 220 Hz blip, an octave and a fifth
  below it, with the note's own second harmonic keeping it audible on a small speaker, and 110 ms
  long instead of 80 so the pitch, not the click, is what he hears. Same 900 ms spacing.
- Everything else is 8.6.

## 8.8-mlkit (versionCode 72) - the biggest photo, with the face mapped honestly

- His camera's plain JPEG list tops out at 2336x1080 (2.5 MP) and the largest 4:3 in it is
  1440x1080 (1.6 MP). The 4:3 preference was therefore costing him pixels.
- New rule: the largest 4:3 is kept only when it is at least six tenths of the biggest of any shape;
  otherwise the biggest of any shape is used and the face box is mapped by aspect instead of by
  fraction - when the still is wider it covers the same width and only the middle band of the
  height, so the vertical mapping is scaled and centred. That is what keeps the light numbers on
  his face on a 2.16 to 1 still.
- The report now prints three things plainly: every JPEG size the camera offers, every high
  resolution JPEG size it offers (getHighResolutionOutputSizes), and which still was chosen and why.

## 8.9-mlkit (versionCode 73) - the final one: the big still, with a floor under it

- The large still: the camera exposes its 13 megapixel sizes only through the high-resolution list,
  which cannot share a session with the preview and the analysis stream. So a photo now closes the
  guidance session, opens a still-only session at the largest 4:3 the high-resolution list offers
  (4160x3120 expected on this sensor), takes the shot, and rebuilds the guidance session the moment
  the file is written.
- Every failure path is one place, highResFailed: session refused, capture request threw, no picture
  within six seconds, or the rebuild failing. It marks the large still broken for the rest of the
  session, rebuilds guidance, and retries the ordinary capture automatically in the same press, so
  he always gets a photo and never has to press twice.
- He hears "Taking the big photo. One moment." before the swap, because the reconfiguration is a
  moment of silence and silence makes him think the work stopped. The shutter click still marks the
  capture itself.
- The report prints the ordinary JPEG list, the high-resolution list, which still was chosen and why,
  and which path each photo took.
- Size choices are recomputed on every camera open, not only the first, so a flip to the other lens
  cannot leave a stale size behind.

## 8.10-mlkit (versionCode 74) - what the photo path was actually doing

- The report no longer confuses the two sizes. It prints "Last photo written: <dims>, <bytes>, via the
  large still or the ordinary capture", then "Large still size: <w>x<h>, path in use or given up",
  then "Ordinary still size, used only when the large still is unavailable". 8.9's single "Still
  chosen" line was the ordinary fallback size and read as if the large still had been thrown away.
- Failures during a rebuild: a shot pressed while the session was being rebuilt counted as a failure.
  It now waits, retrying up to four times at 350 ms, and only speaks the "still starting" line if the
  session really is not coming back. That was the likely source of "photos taken 8, failed 6": the
  large still rebuilds the session after every shot, and an auto shot landing in that window threw.
- No face and too dark are now different facts. If the face box at the shot is too small to trust,
  the line is "No face was found in the photo, so the light on your face could not be checked", and
  the result text says "No face in the photo" instead of "Faces 0".
- Face mapping onto the still is orientation aware: if the still was written the other way round from
  the analysis frame, the box is rotated onto it (90 and 270 both handled) and the report says which
  mapping was used.
- Contradiction guard: if the still reads dark on his face but the live frame read his face as bright
  at that moment, no lighting verdict is given at all and the report says the two disagreed.

## 8.11-mlkit (versionCode 75) - the three faults from his 8.9 report, closed

- The large still is the full 4:3 frame. The size rule inside chooseHighResSize aims at the shape of
  the analysis frame (640x480, 4:3), so from his own list 4128x3096 4128x2322 4128x1908 3088x3088 the
  one picked is 4128x3096, not a wider crop. Checked by running the real method against that exact
  list: it returns 4128x3096. With no high-res list offered it returns null and the ordinary capture
  is used, so nothing can be left without a photo.
- The rebuild window is longer: a shot that lands while the session is being rebuilt now waits up to
  ten tries at 350 ms (three and a half seconds) instead of four (1.4 s). A 12 megapixel write plus a
  session rebuild on this phone can take seconds, and the short window was still able to give up.
- "No face in the photo" and "The photo is too dark" can no longer appear in the same result text at
  all. The on-screen result used to prepend "No face in the photo" whenever the live frame had no
  face, even when the still itself had one and the light had been measured on it. That sentence now
  belongs only to the still's own check, and the check's branches are exclusive.
- Verified by running the real decision chain against his numbers: a well lit still with a face light
  of 138 gives no problem line at all, a genuinely dark still still says too dark, a still with no
  face gives only the no-face sentence, and a still that reads dark while the live frame read 138
  gives no light verdict.

## 8.11-small (versionCode 76) - NOT SHIPPED, he said no

Built because the 28.4 MB APK would not travel as a file on any channel, and he was asked first.
His answer was no: do not change the app, leave it as it is. So 8.11-small never went to him, the
source files, the build script and the manifest are back at the 8.11-mlkit state (commit 7c5a172),
and 8.11-mlkit is the build that stands. The notes below are kept only so nobody repeats the size
work blind. Do not rebuild from them without his word.

The small build is parked at VideoRecorder-8.11-small.apk, 13,936,684 bytes,
sha256 d00167810faec1f138e1836a529a6318645188fbb0b8c03b31963f5eb15ef24e, for the record only.

- Nothing about guidance, thresholds, the photo path or the controls changed. The only thing that
  changed is what is packed into the APK: 28.4 MB down to 13.3 MB.
- MediaPipe is gone: libmediapipe_tasks_vision_jni.so for both ABIs (22.5 MB unpacked), the
  face_landmarker, selfie_segmenter and blaze_face model files, and the tasks-core and tasks-vision
  jars. His own report showed MediaPipe at zero frames for a whole session, so on his phone every
  frame was already judged by ML Kit and the Haar detector. MpFace, MpFaceMesh and MpSeg are kept as
  small classes with the same shape that report "not in this build", so the report says what is
  happening instead of crashing, and every call takes the same branch it took on his phone.
- Cost, stated plainly: the MediaPipe head-turn, chin-ratio and distance readings, and the "light is
  behind you" hint from the segmenter, are gone for good rather than dormant. They never produced a
  reading on his phone in the 8.9 report, so nothing he has heard changes. If one of them had ever
  come alive on a future phone, it will not now.
- ML Kit stays bundled and offline, with all 14 model files. No INTERNET permission, no change to
  the signing key.

## 8.12 (versionCode 77) - the name he reads

- The launcher name is "Accessible Video Recorder", set once in the manifest's application label. The
  activity has no label of its own, so the home screen, the app switcher and Settings all show that
  one name; there is no second string that could disagree.
- The permission line that sends him into Settings used to say "apps, Video Recorder"; it now names
  "Accessible Video Recorder" in English, Hindi and Gujarati, so it cannot point him at a name that
  no longer exists.
- Package id unchanged: com.instinct.videorecorder, so it installs over the current app with no
  uninstall and no lost data. versionCode 77, versionName 8.12, shown in the report's "App:" line.
- Nothing else changed: same code, same guidance, same thresholds, same photo path, same signing key.
  The videos still land in Movies/Video Recorder, which is a folder name, not the app name.

## 8.13 (versionCode 78) - naming the stage a photo is lost at, and one silent retry first

- His 8.12 report said "photos taken 6, failed 4" with the large still working (4080x3060 on the back
  camera). Four counts with no stage is not enough to fix anything, so every way a shot can be lost
  now has its own counter and the ANSWERS FIRST block carries one line: lost of attempts, then
  capture request, large still save, ordinary save, file write, large still session refused, no
  picture in six seconds, photo mode never came back, silent retries that then worked, and the last
  stage by name.
- A capture request that throws is now retried once silently before he is told anything. The usual
  cause is the guidance session being rebuilt at the instant the press lands, which is the app's own
  doing, so it should not reach him as "the photo could not be taken". Only a second failure is
  counted and spoken.
- A large still whose save throws now goes through the existing fallback instead of counting a lost
  photo: the still is marked broken for the session, the guidance session is rebuilt, and the same
  press takes an ordinary photo, with the stage counted for the report.
- Nothing about the name, the tones, the guidance lines or the photo result wording changed.

## 8.14 (versionCode 79) - the flashlight switch, and the back camera treated as the main camera

- New control in Settings: "Flashlight for photos", a checkbox after Loud mode. It is a real,
  TalkBack-reachable control: the label is set once through trLabel, and the switch puts its own state
  into the content description, refreshed when it takes focus, so swiping to it reads "auto. It fires
  only when the light is low" or "off" without a press. Pressing it speaks "Flashlight on auto..." or
  "Flashlight off." and the choice is remembered.
- Default is auto. Reason: a black photo in a dark room is the case this exists for, and the flash only
  fires when the light the guidance already measures is under 80, so it is not a surprise in a lit room.
- The flash is set on the still request only, as FLASH_MODE_SINGLE, for both the large still and the
  ordinary one. The recording request is untouched, and shouldFlash() returns false while recording, so
  the light cannot fire mid-video and cannot break a recording. If the camera reports no flash, the
  switch says so and the flash is never requested.
- The report's ANSWERS FIRST block gains a "Flashlight:" line with the mode, how many times it has
  fired, and which camera is in use, so the back camera and the flash can be checked from his report.
- The back camera is not a secondary path: it goes through the same choosePhotoSize, the same
  chooseHighResSize, the same guidance, the same no-face coaching and the same controls. His 8.12
  report already showed it writing 4080x3060 through the large still.
- Per-stage photo failure counters and the single silent retry from 8.13 are in this build too.

## 8.15 (versionCode 80) - light during recording, back and front

- New switch in Settings, directly after the photo flashlight: "Keep a light on while recording",
  default off. TalkBack-reachable, one label, and it reads its own state on focus ("on. The back
  camera light stays lit" / "on. On the front camera the screen turns white" / "off") as well as
  speaking on change. The choice is remembered.
- Back camera: the torch is set as FLASH_MODE_TORCH on the running session's repeating request when
  the recording starts, and set back to OFF the moment it stops. If the camera refuses, the refusal is
  counted, the report says so, and he hears "The camera would not keep the light on while recording."
  rather than being left with a switch that silently does nothing.
- Front camera: it has no LED, so the screen itself is the light. A white sheet over the preview plus
  screen brightness at maximum, shown for the whole recording when the switch is on, and for about a
  second around a still when the photo flashlight is on auto and the light is low. Brightness is put
  back exactly as it was when the light goes off.
- The report's ANSWERS FIRST block gains a "Light while recording:" line: on or off, whether the torch
  is held now, how many times the torch was refused, how many times the screen light was used, and
  which camera is in use.
- Everything else is 8.14 unchanged: guidance wording, tones, thresholds, the photo flashlight switch
  defaulting to auto, the per-stage photo failure counters, the launcher name, the package id and the
  signing key.

## 8.16 (versionCode 81) - the shutter followed the wrong stream

- What was actually wrong: the shutter was played exactly once, but its SoundPool was built with
  setUsage(4), which is USAGE_ALARM. Android treats the alarm stream as something that must be heard
  even with a headset on, so that copy went to the phone's own speaker while everything else in the
  app - guidance, tones, chimes - was already on the media stream and correctly in the headset. On his
  phone the alarm stream was audible on both at once, which is the doubled shutter he described.
- The fix is one line of substance: the shutter now uses the same media usage as every other sound,
  through a single soundAttributes() helper, so it follows the connected device and fires once.
- The speech engine is now given the same media usage explicitly (speechAttributes()), and it is
  re-pointed when the audio output changes, so a headset connected or disconnected mid-session moves
  everything without a restart.
- The report gains a "Sound route" line: which device the sounds are going to now and how many route
  changes have been seen, so the next report can confirm it.
- Nothing else changed: recording light on both cameras, photo flashlight, per-stage failure counters,
  guidance wording, tones, thresholds, name, package id and signing key are 8.15's.

## 8.17 (versionCode 82) - the front camera's large still, the periodic status, the centre word

- Large still on the front camera. His 8.16 report showed the front camera advertising 4128x3096 and
  then refusing the session for it, after which the whole large still was given up for the session and
  he got a 1440x1080 photo. Three things changed: the advertised sizes are tried in order (the 4:3
  ones biggest first, then the rest, three at most); every size is tried twice, first alone and then
  with the preview surface in the session, because some cameras will not configure a session carrying
  only the huge JPEG surface; and one refusal now costs one attempt instead of the feature. Only when
  every size has been refused is the large still marked broken, with the same spoken line as before.
  The report gains "Large still attempts this session" so his next report says exactly which sizes
  were tried and which one wrote.
- A stale session arriving after an attempt was given up now closes itself instead of capturing into a
  reader that no longer exists.
- The automatic status is gone. He said it disturbed him for no reason while framing a shot. Nothing
  periodic is spoken now; the status is spoken only when he presses "What does the camera see?".
- The centre word. It was never a separate utterance: "centred" only existed inside the guidance line,
  and the state-change cut stopped that line before he heard it, which is why the tone fired 17 times
  for 17 entries and the word was never heard. Entering the band now speaks "Centred." as its own
  utterance at the same instant as the tone, and it is protected for 1.6 seconds so no state change and
  no summary can cut it. The report gains "Centre word: said N times, protected from a cut N times".
- Nothing else changed: sound routing on the media stream, the front camera reporting no flash, the
  recording light, the photo flashlight, the per-stage failure counters, guidance wording, name,
  package id and signing key.

## 8.18 (versionCode 83) - one Settings screen, and Settings at the top

- Everything that is a setting now lives behind one button named "Settings", placed at the top of the
  main screen, above the mode switches, so it is the first control he reaches.
- The Settings screen is a plain vertical list with a heading that reads "Settings", then:
  1 Back to the main screen, 2 Guidance language, 3 Quality, 4 Guidance repeat speed, 5 Record sound,
  6 Loud mode, 7 Vibrate once when the face comes to the centre, 8 Flashlight for photos,
  9 Keep a light on while recording, 10 Auto photo, 11 Where is my face now?,
  12 What does the camera see?, 13 Send diagnostic report, 14 Send full diagnostic report.
  Each keeps its own label, its focus-time state reading and its spoken change line.
- Opening Settings speaks "Settings." and moves focus to the heading; the first item is Back, and the
  system back gesture works too. Closing speaks "Main screen." and puts focus back on the Settings
  button. A result panel that was showing comes back when Settings closes.
- Left on the main screen: the mode switch, the camera switch, Start, Pause, Stop, Take a photo, the
  Settings button, and the whole after-the-shot panel (play, pause, save, share, delete, name, record
  another, take another photo). He said those must stay outside, and they do.
- Resume already existed: the Pause button turns into "Resume recording" while paused and continues the
  same file, because the recorder is paused and resumed rather than restarted. Nothing new was needed.
- Nothing else changed: recording light, photo flashlight, sound routing, per-stage counters, guidance
  wording, tones, thresholds, name, package id and signing key are 8.17's.

## 8.21 (versionCode 86) - the automatic shot uses the band that says "centred"

- One change only. The automatic shot is armed and fired by the centre band, the same band that
  sounds the tone and says the word "Centred". The tight-band refusal is gone from the automatic
  path entirely: the fire site and the "already centred when photo mode opens" site both call the
  ungated capture, so there is no second gate left anywhere.
- Why: the app was telling him he was centred and then refusing the shot because he was not inside a
  tighter band he had never been told about and could not find by ear. A photo slightly off centre is
  worth more than a tone that promises a photo and never delivers one.
- Everything else is 8.20: the steady wait (0.6 s quick, 2.6 s a few seconds) with the wait restarted
  by movement over 2.5% of the frame, the re-arm after a second out of the band, one steady visit one
  photo, the restored photo result text, the honest counters, the full report text file, the Settings
  screen, the sound routing, the large still ladder, the centre word.
- The report now says which band the automatic shot uses, and still counts arrivals, arms, fires,
  refusals, frames waited for the camera and dropped face boxes.

## 8.22 (versionCode 87) - the still is looked at by the detector itself, and speech gets to finish

- The light check on a photo needed a live face box from the instant of the shot, and in a dark room
  that box drops out on many frames. When it did, the still was never measured and he was told "No
  face was found in the photo", which blamed his framing for the app's own dropped frame. His photo
  proved his face was plainly in the frame.
- Now, when the live box is missing or too small at the shot, the saved still is analysed by the same
  ML Kit detector that works live: the decoded still is converted to the grey plane the detector
  wants, the detector finds the face, and the box it returns is what the light check measures. The
  report says which route was used ("the detector looked at the still itself, the live box was lost at
  the shot") and counts how often it happened.
- The still is already upright when decoded, because the JPEG orientation is applied at capture, so
  the front camera's 270 turn needs no extra handling here.
- Speech: a state change may no longer cut a line inside its first 450 ms. Six cuts out of 93 lines was
  losing words mid-sentence. The centre word keeps its own longer protection. The report counts the
  cuts held off.
- The 529 dropped live frames and 365 held-backs in his session are the same detector stutter on dark
  frames; nothing is changed for it, and it can no longer cost the light check.

## 8.26 (versionCode 91) - instrumentation only, to settle which box is speaking

He is right that two numbers in one report cannot both be true of one box. 8.24's report said the
shot was centred (photo line: across -2.9%, down +1.1%) while the Centre block said the box was at
91% down and cut off at the bottom edge. Both of those come from the same fields in this build's
predecessor, but from two different instants: the photo line copies curDx/curDy at the moment
takePhoto runs, and the Centre block prints lastBox/lastOffset from the most recent analysed frame,
which can be many frames later and after the camera was reconfigured for the large still. The old
wording ("the box the verdict was made on") made those two instants look like one.

Nothing about guidance, thresholds, the tone, the still path or the recording path is changed in
this build. What it adds is the evidence needed to name the fault:

- Every analysed frame now has a frame number, and the box in the Centre line carries it.
- The photo fact line carries the same identity at the shot: "at the shot the box was centred X%
  across and Y% down on frame #N", so the shot instant and the report instant can be compared.
- A vertical trace line prints the tracked box's vertical centre for the last ten frames, newest
  first, as frame#:percent down the frame. A jump from 46% to 91% in one frame is a bug; a drift
  over ten frames is his face really moving.
- A restart line prints how many times the camera was opened or reconfigured, how long ago, and how
  many frames have been analysed since. If the vertical jump lands on a restart, the reconfigure
  path owns it.

What the next report will prove, in one line each: whether the 91% box is older than the shot box
(frame numbers), whether it moved in one frame or many (trace), and whether it followed a camera
reopen (restart line).

The still-side change built as 8.25 (decode the still honouring EXIF orientation and add the quarter
turn the frame needs, then run the detector on that upright bitmap) rides along, because it was
built and verified before this instruction arrived. It cannot affect the live guidance path: it runs
only when the live box was lost at the shot, and it is wrapped in a catch that falls back.

## 8.27 (versionCode 92) - the tone that outlived the camera, and the raw boxes

The 8.26 report settled one thing and opened another. The photo path is now right: "Face in the
centre, the light is coming from your left", box at 52% across and 45% down, on both photos. The
still side needs nothing more.

What the trace showed: the tracked box sat at 22 to 26 per cent down for ten frames in a row, then
no box at all for the last 21 seconds, while at the shot (frame #116) it had been at 45 per cent.
Those are not one box disagreeing with itself, they are two moments about 300 frames apart. There is
no constant vertical offset in the code path: the box, the spoken line and the tone all read the
same four numbers on the same frame, and the still path and the live path are the same detector.

The fault this build fixes is a real one and it does explain a tone that says centred while the app
says something else. The centre tone is a looping sound: it starts on the frame the guidance says
centred and stops on the frame it says not centred. When the camera goes quiet, no frame arrives, so
nothing ever calls the stop. Every large still reconfigures the camera, which is one to three
seconds of silence, and the report shows the camera was reconfigured four times in one session. The
tone kept sounding through that silence, and the report even claimed "neither sounds without a live
face box", which was not true while the frames were stopped. A 250 ms tick now stops the tone after
700 ms with no analysed frame, and resets the cue so a fresh centred frame starts it again. Nothing
about the band, the target, the words or the meaning of centred is touched.

Also added, to name the next thing in one report instead of another five builds:
- The raw boxes the detector itself returned on the newest frame it ran on, before the tracker
  touched them: count, each box's centre across and down, its width and its score. If the tracker
  picked a false box while a real face was also on the frame, this line shows both.
- The box's own frame number, not the report's frame number. 8.26 printed the current frame number
  next to a box that could be hundreds of frames old, which made a 21 second old box look current.
- Each trace entry now carries the tone and the words for that same frame, e.g.
  "#431:23% [tone off, words down]".
- A count of the frames where the tone sounded while the words for the same frame did not say
  centred, and a count of the times the tone was stopped for lack of frames.
- The photo line's face count is now labelled as the live detector on the frame the photo was taken
  on, so it can never be read as the still's own result.

## 8.28 (versionCode 93) - backlight on the still, and the cut that was counted but not stopped

The geometry half of the photo result is right and is not touched: 6.0% right of centre and 1.3%
below the middle matched the photo he sent.

The light half was wrong for a plain reason. The still never measured the light around his face at
all: the only backlight sentence in the photo check was driven by the live segmenter's answer at the
instant of the shot, so a photo taken against a bright window with his face in shadow came back as
"No problem found" whenever the live segmenter had not called it. The report's own numbers showed
it: face box average 140, middle of the frame 181.

8.28 measures a ring around his face on the still's own pixels, the box widened by half its size on
every side and clipped to the frame, and applies the same rule the live warning uses (MpSeg): a
surround over 80, and a face more than 25 darker than that surround. When that holds it says "The
light is behind you.", adds "The light is coming from your left/right." when one side of the ring is
more than 25 brighter than the other, and advises "Turn around so the light is in front of you."
Behind him now wins over which side of his own face is brighter, because "turn a little" is the
wrong instruction when the window is behind him. Every one of those sentences already existed in
Hindi and Gujarati, so nothing new needs translating.

The speech cut was a leftover. cutSpeechForNewState counted the line as held off and then stopped
the engine anyway, so the report said "speech cuts held off" while the cut happened. The stop is
gone. A new guidance line now queues behind a line that started less than 1.2 seconds ago, so a
sentence in progress finishes, and only a line older than that is replaced, close to its end. Both
paths are counted separately in the report.

## 8.29 (versionCode 94) - one report, and one spoken choice of where it goes

The short report is gone. There is one button, "Send full diagnostic report", pinned at the top of
the main screen where the short one used to be, so nothing about the report itself changed.

Where it goes is now decided by what his phone actually offers, not by a package name written into
the app. On the press, before the report is built, the app asks Android which installed apps accept a
text share, and records the answer in the report itself: "when he last pressed the report button, his
phone advertised these apps for a text share: ...". Then:

- Telegram and Instinct both present: a dialog titled "Send the full report" with Telegram, Instinct
  and Cancel. TalkBack reads the title and each button as he swipes to it. The app speaks the
  question itself only when TalkBack is off, so the two voices never read the same words.
- Only Telegram: straight there, "The full report is going to Telegram. Press send."
- Only Instinct: straight there, "The full report is going to Instinct."
- Neither: the normal Android chooser, "Choose where to share it."

If Instinct refuses at that instant, he hears "Instinct could not take the report, so it is going to
Telegram." and it goes there. The manifest gains one intent query for ACTION_SEND text/plain, which
Android 11 and later need before they will answer that question at all. No permission, no INTERNET,
no server, and nothing about photos or videos is touched.

Instinct's package is co.instinct.mobile, taken from its own Play Store listing, which also says he
can "share anything directly from other apps". That listing is evidence, not proof, which is why the
app asks the phone rather than trusting it: if his phone never lists Instinct, the report says so and
the button still works.

## 8.30 (versionCode 95) - the backlight rule that a one-sided window can pass

His own numbers showed the hole: surround 132 against a face of 112, with one side of the surround at
172. The average gap was 20, the rule wanted 25, and a plainly backlit photo came back clean.

The average rule alone cannot see a window on one side, because the dark half of the room pulls the
ring average down toward his face. So there are now two tests, and either one is enough:

- average rule, unchanged from the live warning (MpSeg): surround over 80 and a face more than 25
  darker than the surround. This is the face in shadow against a bright wall.
- bright patch rule: the brightest part of the ring is over 100 and at least 40 points brighter than
  his face. Forty points is a window, not a lamp: a lamp to one side lights the near cheek as well,
  which lifts the face average with it, so a raking lamp does not fire this.

On his numbers the first says no and the second says yes (172 against 112, a gap of 60), which is the
answer he needed.

The direction sentence is unchanged and follows the same convention as the face's own left and right:
the saved picture is not mirrored, so a brighter right side of the picture is light on his left. His
surround was brighter on the picture's left, which is his right, and that is what the face test had
already told him. To settle that convention on his own phone rather than on the comment, the report
now prints both boxes' horizontal positions: "the live box at the shot sat at X% across in the live
frame and the face in the still sits at Y% across in the saved picture, so a mirror flip between the
two would put them on opposite sides of 50". If those two ever sit on opposite sides of 50, the still
is mirrored and every left and right in the photo result has to be reversed.

The report also names which rule fired, so the next photo is checkable at a glance.

# WHAT THE NIGHT OF 14 DECEMBER ESTABLISHED ON HIS PHONE - DO NOT UNDO ANY OF IT

Every line below was confirmed by his own report from the phone, and the sentence in quotes is the
proof as it came back. A future build that changes any of these five things must beat the proof, not
the comment.

## 1. The still must be analysed by the detector on the decoded photo
Proof: "Face found in the still by the detector: 3 times", "Face mapping on the still: the detector
found the face in the still itself, the live box was lost at the shot", and photo results reading
"Face 1.5% left of centre. Head 1.4% below the middle." on all three photos, at 45 to 46 per cent
down and 48 to 51 per cent across, which matched the pictures.
Do not go back to mapping the live box onto the still by aspect alone, and do not assume the still is
upright: the EXIF turn plus the quarter turn the frame needs is what made this work.

## 2. An empty box must never produce a position or a light number
Proof: the "faces 0 ... face light -1 ... one at the edge" lines are gone; the same photos now read
"face light 147" and "face light 150" with no no-face sentence anywhere.
Do not print a light number, a position offset or a distance when the box that was used is empty or
older than the frame. Say nothing rather than something plausible.

## 3. The tone must stop when no frame arrives
Proof: the trace in his report reads "#718:47% [tone on, words in] #717:47% [tone on, words in] ...
#709:46% [tone on, words in]", the tone and the words agreeing on every frame shown, with the vertical
steady at 46 to 47 per cent, which is the target. Before this, the tone kept looping through every
camera reconfigure because nothing called the stop when frames stopped.
Do not remove the 700 ms watchdog in repeatTick or the cueGate.reset() beside it, and do not raise the
threshold without his word: the tone claiming centred while the camera is not looking is the exact
contradiction he complained about for five builds.

## 4. Speech must queue rather than be cut
Proof: "Speech cut on a state change 0", "lines handed to speech 79, started 74", "Speech cuts held off
because the line had just started: 2"; then a later session with 491 lines handed and 464 started,
"new lines queued behind a line that had just started 1", "old lines replaced after 1.2 s 0".
Do not put engine.stop() back into cutSpeechForNewState, and do not flush a guidance line that started
less than 1.2 seconds ago. The centre word keeps its own flush.

## 5. Backlight needs the bright-patch rule as well as the average rule
Proof: "brightest patch around the face 184 with a gap of 62 to the face, backlight from the still yes
(average rule no, bright patch rule yes)", and what he heard: "The light is behind you. The light is
coming from your left. Turn around so the light is in front of you."
The average rule alone is blind to a window on one side: his earlier numbers were surround 132 against
a face of 112, a gap of 20, while one side of the surround was 172. Keep both tests.

## 6. The left and right convention in the photo result is confirmed
Proof: "the live box at the shot sat at 51% across in the live frame and the face in the still sits at
52% across in the saved picture", so there is no mirror flip, and a brighter picture-right side really
is light on his left. If those two ever land on opposite sides of 50, the still has become mirrored
and every left and right in the photo result must be reversed.

## 7. The Instinct share path is real
Proof: the report's own delivery line lists "Instinct (co.instinct.mobile)" among the advertised apps,
and the file arrived in his Instinct chat. The one button plus the spoken choice is what he uses now;
the short report button is gone for good and must not come back.

## 8.31 (versionCode 96) - which way to turn, and the light no longer swallowed by the frame

He turned to all four sides and heard "Turn around so the light is in front of you" every time. A fact
with no direction is not something a blind user can act on, so the backlight sentence now says which
way to go, using the bright patch he already had: "The bright light is on your right. Turn to your
right." The picture is not mirrored, so a brighter picture-left side is light on his right, and he
turns to his right; the mirror check printed in 8.30 is what makes that trustworthy. When the two
sides are within 25 of each other the app says the old sentence without a side rather than inventing
one.

The light also had no voice of its own: it only ever arrived attached to the centring line, so while
he worked on the frame he was never told that the light had come right. It now has its own
announcement on a change of state and nothing else: "The light is on your face now." when it improves,
the dark warning when it does not, and the backlight sentence when the window is behind him. It is
held as pending and spoken by the 250 ms tick only when the voice is free, dropped after five seconds
if a line was speaking, and never spoken over a line in progress. The report counts both outcomes.

"Everything is right, I am taking a big photo": the sentence is true of the frame it is built from,
because it only exists when the words for that frame say centred, the distance is good and the light
is good. What was false was the timing: it was queued behind a line and arrived after he had moved,
and the automatic shutter can fire in the tone's margin, which is wider than the words. So the perfect
line is now added only when the voice is free and can never arrive late, and the report counts
automatic shots that fired while the words for that frame did not say centred, so the size of that
margin is visible instead of argued about.

## Delivery rule, from his word on 14 December
Give the raw link first, every time, for every build:
https://raw.githubusercontent.com/<user>/<repo>/main/AccessibleVideoRecorder-<version>.apk
The GitHub Pages copy at https://rathodhiren066.github.io/video-recorder/AccessibleVideoRecorder-<version>.apk
publishes minutes later and is the nicer address to offer once it is live. A build at night is urgent,
so the raw link is the one that always resolves, and the Pages link is the follow-up, never the first.
Verify either one by downloading it back and comparing the sha256 with the built file.

## 8.32 (versionCode 97) - the light announcement actually gets said

8.31 built the light announcement and then dropped all fourteen of them: it waited for the voice to be
free, and the centring line occupies the voice almost permanently, so it starved. That is a priority
problem, not a timing one.

Now: a change of light must hold for 600 ms before it counts (a flicker is not a change), it is spoken
at the first gap in the speech, and if a line is still going after 1.2 seconds it takes the voice the
way the centre word does. One short sentence, at most once every 8 seconds, and if the light has moved
again by the time it is due it is dropped rather than saying something no longer true. The report
counts changes seen, spoken, skipped for the rate limit and dropped for a quiet camera or a stale
state, so a starvation would show as a number rather than a silence.

The backlight side sentence is left exactly as it was: it says the side when the two sides differ by
more than 25 and refuses to invent one when they are close, which is what his 186 against 170 session
proved it does.

## Delivery rule, corrected by his word later on 14 December
The APK files are not reaching him at all, on Telegram or anywhere. So a build is delivered as a
LINK and nothing else, and no attachment transfer is expected or relied on:
1. raw link first, always: https://raw.githubusercontent.com/<user>/<repo>/main/AccessibleVideoRecorder-<version>.apk
2. the GitHub Pages copy follows once it resolves: https://rathodhiren066.github.io/video-recorder/AccessibleVideoRecorder-<version>.apk
3. verify whichever link is given by downloading it back and comparing the sha256 with the built file.
This supersedes the earlier "the file comes from Telegram" arrangement. Every build keeps its own
versioned filename; nothing is overwritten, renamed or deleted, so an older build stays downloadable
as a rollback.

## The site front page, from 16 December
https://rathodhiren066.github.io/video-recorder/ now serves a short page that names the newest build
and links straight to it, approved by him. index.html holds one marked block, between
<!-- newest-build --> and <!-- /newest-build -->, and tools/set-newest.py rewrites only that block:
  python3 tools/set-newest.py 8.33
It refuses to run if that APK is not in the repo folder or if the marker block is not exactly one.
Run it on every publish, before the push, so the page can never go stale again.
The old web recorder page that used to be index.html is kept untouched as old-web-app.html; nothing
was deleted, and no APK was touched, renamed or overwritten.
