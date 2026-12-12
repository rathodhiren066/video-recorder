# MASTER COPY - version 2.3 (versionCode 15)

This is the build the user approved and is running on his phone. Do not modify it.

- APK: VideoRecorder-2.3.apk, 11,354,941 bytes
- sha256: 24ddcde2cbf62783151c21debf30ccfe53766719c1aca859dc77fa3af25e4844
- versionName 2.3, versionCode 15
- Signed with keystore.jks (alias vr), cert SHA-256 b2f73366a04205920810ca4f346a009304996e1fae5c8617744f427b1db05a85
- Rollback URL: https://rathodhiren066.github.io/video-recorder/VideoRecorder-master-2.3.apk
- Git tag: master-2.3

What 2.3 contains: MediaPipe BlazeFace detector with single-face lock tracking, guidance with
no gaps and fine steps, light warning, centred chime that fires with the announcement,
readable guidance states, 10 second jitter window, full diagnostic report with Voice,
Centre, Stability and Detector lines. No network permission. Speech via the phone's own
engine, or TalkBack when the app's engine does not start.

To rebuild this exact version: build.sh with the toolchain described in the repo's
source/BUILD.md, using the keystore here.
