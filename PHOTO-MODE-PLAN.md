# Photo mode: plan only, nothing built

Status: planning only. Nothing in this file is implemented. He was explicit about this:
photo mode comes later, and for now the only job is to keep the plan so it is not lost.

> "फोटो मोड बाद में आएगा, अभी इस पे काम नहीं करना, बस बैकअप प्लानिंग बना के रखना."

## What he asked for, in his own terms

1. The same guidance as video mode. Same spoken lines, same thresholds, same tone on
   entering the centre. Nothing about the guidance changes for photos.
2. The same status sentence, so he hears where he stands before the photo is taken.
3. An auto-capture switch: when it is on, the app takes the photo by itself once the face is
   centred, without him pressing anything.
4. A manual capture option, for when he wants to decide.
5. One switch between video and photo, and it must announce plainly which mode is on:
   "Photo mode on" and "Video mode on".

## Shape of the build when it happens

- Mode switch: one button, its label changes with the mode, and pressing it speaks the new
  mode. The recording buttons hide or disable in photo mode; the capture buttons do the
  reverse. Everything reachable by TalkBack, nothing visual-only.
- Auto-capture: a checkbox. When it is on, the app waits for the centred state to hold (the
  same settle the status sentence uses) and then captures once, says "Photo taken", and
  waits for him to leave the centre zone before it will capture again, so it cannot fire
  twice for one pose.
- Manual capture: a button, always available in photo mode.
- Capture itself: Camera2 still capture at the highest JPEG size the sensor offers, saved to
  the app's pictures folder, then the existing Save and Share buttons reused as they are.
- Everything stays offline: no INTERNET permission, as now.

## What must not change

- Guidance wording, thresholds and the centred tone: untouched, exactly as approved.
- The status sentence: the same sentence in photo mode, at the same 10 second cadence.
- The counters must keep moving together: entered = announced = tone played.

## Open questions for him, when the time comes

- Should auto-capture take one photo per pose, or keep taking photos while he holds still?
- Should a photo be saved to the phone gallery automatically, or only when he presses Save,
  as video does today?
- Should the flash be used when the room is dark, given the light warning he already hears?
