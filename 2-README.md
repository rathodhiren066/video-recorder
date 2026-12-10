# Video recorder (spoken guidance)

A single-page video recorder built for blind and low-vision users on Android with Chrome and TalkBack.

- Video only. There is no photo mode.
- Front and back camera, with a button to switch.
- Pause and resume while recording.
- Spoken face-framing guidance through TalkBack: face in frame, centred, move left, move right, move up, move down, cut off at an edge, move closer, move back.
- Quality selector: High 1080p (default), Medium 720p, Low 480p.
- Save the finished video to the phone, or share it with any app.

Every control is a real button or form control with an accessible name, so TalkBack reads it and a double tap activates it. Nothing depends on a single tap, a long press, a swipe or a drag.

Open the app: https://rathodhiren066.github.io/video-recorder/

Face detection uses MediaPipe BlazeFace. The model is embedded in `index.html`; the MediaPipe runtime is loaded from a CDN on first use.
